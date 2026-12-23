-- Whatever moves or turns off an alarm says so. Today is Mon 2026-12-21, 10:00.
begin;
\ir helpers/setup.psql
select * from no_plan();
create function tests.cap(p jsonb, r text default gen_random_uuid()::text) returns jsonb language sql as
  $$ select app.run(tests.ana(), 'capture', jsonb_build_object('items', p, 'request_id', r)) $$;
create function tests.org(p jsonb) returns jsonb language sql as
  $$ select tests.w(tests.ana(), 'organize', jsonb_build_object('changes', jsonb_build_array(p))) $$;
create function tests.id(p text) returns uuid language sql as
  $$ select id from public.tasks where user_id = tests.ana() and title = p $$;
create function tests.plan(p_day text, variadic p text[]) returns jsonb language sql as
  $$ select tests.w(tests.ana(), 'plan_day', jsonb_build_object('day', p_day, 'expected_today', '2026-12-21',
       'task_ids', (select jsonb_agg(tests.id(x) order by n) from unnest(p) with ordinality as y(x, n)))) $$;
create function tests.had(p jsonb, t text) returns boolean language sql as
  $$ select exists (select 1 from jsonb_array_elements_text(p -> 'warnings') w where w like '"' || t || '" tenía alarma%') $$;

select tests.cap('[{"title":"Lejos","day":"2026-12-24","start_time":"09:00"},{"title":"Pronto","day":"2026-12-23","start_time":"10:30"},
                   {"title":"Callada","day":"2026-12-24","start_time":"12:00","rings":false},{"title":"Otra","day":"2026-12-24","start_time":"18:00"},
                   {"title":"Suya","day":"2026-12-22","start_time":"20:00"},{"title":"Sin hora"}]');

create temp table r as select tests.plan('2026-12-22', 'Lejos', 'Suya', 'Callada') as a;
select is(a ->> 'ok', 'true', 'the plan is confirmed') from r;
select is(tests.had(a, 'Lejos'), true, 'planning a task on another day warns about its alarm') from r;
select is(tests.had(a, 'Suya'), false, 'one that was already on that day does not') from r;
select is(tests.had(a, 'Callada'), false, 'nor one without alarm') from r;
update r set a = tests.plan('2026-12-21', 'Pronto');
select is(a -> 'warnings' ->> 1, '"Pronto" suena pronto, a las 10:30 am. Abre Isiteki para que el teléfono se entere a tiempo.',
  'planned for today within the hour: it says to open the app') from r;
update r set a = tests.org(jsonb_build_object('action', 'elegir', 'id', tests.id('Otra'), 'day', '2026-12-21'));
select is(tests.had(a, 'Otra'), true, 'choosing it for another day warns') from r;
update r set a = tests.org(jsonb_build_object('action', 'elegir', 'id', tests.id('Otra'), 'position', 1));
select is(a -> 'warnings', '[]'::jsonb, 'only changing its place does not') from r;
select tests.cap('[{"title":"Nueva","day":"2026-12-24","start_time":"07:00"}]');
update r set a = tests.org(jsonb_build_object('action', 'reemplazar', 'id', tests.id('Suya'), 'new_id', tests.id('Nueva')));
select is(tests.had(a, 'Nueva'), true, 'entering another day in place of one warns') from r;
update r set a = tests.org(jsonb_build_object('action', 'editar', 'id', tests.id('Nueva'), 'rings', false));
select is(tests.had(a, 'Nueva'), true, 'turning it off warns: the phone may still have it') from r;
update r set a = tests.org(jsonb_build_object('action', 'editar', 'id', tests.id('Nueva'), 'rings', false));
select is(a -> 'warnings', '[]'::jsonb, 'one already off does not') from r;

-- A capture from before 22 Dec whose answer was lost, sent again after its stored answer was cleaned.
insert into public.tasks (user_id, title, place, client_id) values (tests.ana(), 'Vieja', 'inbox', 'viejo#1');
select tests.cap('[{"title":" Vieja "}]', 'viejo');
select is((select count(*)::int from public.tasks where user_id = tests.ana() and title = 'Vieja'), 1, 'it is not duplicated');
delete from public.requests where user_id = tests.ana() and request_id = 'viejo';
select tests.cap('[{"title":"Distinta"}]', 'viejo');
select is((select count(*)::int from public.tasks where user_id = tests.ana() and title = 'Distinta'), 1, 'and another task with that name is still saved');
select * from finish();
rollback;
