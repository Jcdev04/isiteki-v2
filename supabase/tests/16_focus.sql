-- Spec 09: one focus session at a time, the same on every device; and the antivision.
begin;
\ir helpers/setup.psql
select * from no_plan();

-- The clock of the tests says 21 Dec 2026, 10:00 in Lima.
create function tests.ms(p_local text) returns bigint language sql as $$ select (extract(epoch from p_local::timestamp at time zone 'America/Lima') * 1000)::bigint $$;
create function tests.f(p_actor uuid, p_id int, p jsonb) returns jsonb language sql as $$
  select tests.w(p_actor, 'focus', jsonb_build_object('id', format('00000000-0000-4000-8000-0000000000%s', p_id), 'started_at', tests.ms('2026-12-21 10:00'), 'phase', 'work',
    'round', 1, 'phase_min', 25, 'work_min', 25, 'rest_min', 5, 'ends_at', tests.ms('2026-12-21 10:25'), 'worked_sec', 0, 'revision', 0) || p) $$;
create function tests.home() returns jsonb language sql as $$ select app.run(tests.ana(), 'home', '{}') -> 'focus' $$;

create temp table x as select tests.task(tests.ana(), '{"title":"Demo","day":"2026-12-21"}') as mine, tests.task(tests.beto(), '{"title":"Ajena"}') as other;
select is(tests.home() -> 'current', 'null'::jsonb, 'no session, nothing');
select is(tests.f(tests.ana(), 10, jsonb_build_object('task_id', (select mine from x))) ->> 'ok', 'true', 'a session starts');
select is(tests.home() -> 'current' ->> 'title', 'Demo', 'any device sees it, with its task');
select is((tests.home() -> 'current' ->> 'ends_at')::bigint, tests.ms('2026-12-21 10:25'), 'and when it ends');
select tests.at('2026-12-21 10:10');
select is(tests.home() ->> 'today_sec', '600', 'what runs counts by the clock');
select tests.at('2026-12-21 11:00');
select is(tests.home() ->> 'today_sec', '1500', 'and never more than its part');

-- The highest revision stays.
select tests.f(tests.ana(), 10, '{"revision":2,"ends_at":null,"left_sec":300}');
select is(tests.home() ->> 'today_sec', '1200', 'paused: what is left does not count');
select tests.f(tests.ana(), 10, '{"revision":1}');
select is(tests.home() -> 'current' ->> 'revision', '2', 'an old one that arrives late changes nothing');
select is(tests.f(tests.ana(), 10, '{"revision":3}') ->> 'ok', 'true', 'and it goes on');

-- One at a time.
select tests.f(tests.ana(), 11, jsonb_build_object('started_at', tests.ms('2026-12-21 10:50'), 'ends_at', tests.ms('2026-12-21 11:15')));
select is(tests.home() -> 'current' ->> 'id', '00000000-0000-4000-8000-000000000011', 'the new one takes the place');
select is(tests.home() -> 'current' ->> 'title', 'Enfoque', 'without a task it has a name');
select is(tests.home() ->> 'today_sec', '2100', 'and the time of the old one is kept');
select tests.f(tests.ana(), 12, jsonb_build_object('started_at', tests.ms('2026-12-21 09:00'), 'ends_at', tests.ms('2026-12-21 09:25')));
select is(tests.home() -> 'current' ->> 'id', '00000000-0000-4000-8000-000000000011', 'one that started before and arrives late does not take it');
select is(tests.home() ->> 'today_sec', '3600', 'but its time counts');
select tests.f(tests.ana(), 11, '{"revision":1,"worked_sec":700,"phase":"ready","ended":true}');
select is(tests.home() -> 'current', 'null'::jsonb, 'ended, it goes');
select tests.f(tests.ana(), 11, '{"revision":9}');
select is(tests.home() -> 'current', 'null'::jsonb, 'and never comes back');
select is(app.run(tests.ana(), 'week', '{}') ->> 'focus_sec', '3700', 'the week adds it');
select is(app.run(tests.ana(), 'week', '{"day":"2026-12-28"}') ->> 'focus_sec', '0', 'each week its own');

-- Nobody else's, and nothing strange.
select is(app.run(tests.beto(), 'home', '{}') -> 'focus' ->> 'today_sec', '0', 'the partner does not see it');
select is(tests.f(tests.beto(), 11, '{"revision":10}') ->> 'code', 'INVALID_INPUT', 'nor can change it');
select tests.f(tests.ana(), 13, jsonb_build_object('task_id', (select other from x)));
select is(tests.home() -> 'current' ->> 'title', 'Enfoque', 'the task of another person is not named');
select is(tests.f(tests.ana(), 14, '{"phase":"siesta"}') ->> 'code', 'INVALID_INPUT', 'an unknown part is refused');
select is(tests.f(tests.ana(), 14, '{"ends_at":null}') ->> 'code', 'INVALID_INPUT', 'running without an end is refused');
select is(tests.f(tests.ana(), 14, '{"started_at":1}') ->> 'code', 'INVALID_INPUT', 'a date of another time is refused');
set local role authenticated;
select throws_ok('select * from public.focus_sessions', '42501', null, 'the table is not read directly');
reset role;

-- The antivision.
select is(tests.w(tests.ana(), 'save_profile', '{"antivision":" Seguir igual a los 40 "}') ->> 'ok', 'true', 'the antivision is saved alone');
select is(app.run(tests.ana(), 'home', '{}') -> 'profile' ->> 'antivision', 'Seguir igual a los 40', 'and read');
select is(app.run(tests.ana(), 'home', '{}') -> 'profile' ->> 'name', 'Ana', 'the name stays');
select tests.w(tests.ana(), 'save_profile', '{"name":"Anita"}');
select is(app.run(tests.ana(), 'home', '{}') -> 'profile' ->> 'antivision', 'Seguir igual a los 40', 'and the name does not erase it');
select is(tests.w(tests.ana(), 'save_profile', '{}') ->> 'code', 'INVALID_INPUT', 'nothing to save is refused');
select is(tests.w(tests.ana(), 'save_profile', jsonb_build_object('antivision', repeat('a', 241))) ->> 'code', 'INVALID_INPUT', 'too long is refused');

select * from finish();
rollback;
