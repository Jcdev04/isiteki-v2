-- Three tasks for tomorrow, and the time worked on each task.
begin;
\ir helpers/setup.psql
select * from no_plan();

create temp table t as select
  tests.task(tests.ana(), '{"title":"A"}') as a, tests.task(tests.ana(), '{"title":"B"}') as b,
  tests.task(tests.ana(), '{"title":"C"}') as c, tests.task(tests.beto(), '{"title":"Ajena"}') as other;

-- ------------------------------------------------------------------- three
select is(app.run(tests.ana(), 'summary', '{}') ->> 'plan_min', '3', 'the number travels: the app asks for the same one');
select is(app.run(tests.ana(), 'home', '{}') -> 'summary' ->> 'plan_min', '3', 'also in what the app loads');
-- Confirmed with two before the change: it still counts.
insert into public.day_plans (user_id, day, confirmed_at, rest) values (tests.ana(), '2026-12-22', '2026-12-21 09:00-05', false);
select is(app.run(tests.ana(), 'streak', '{}') ->> 'streak', '1', 'a plan confirmed before stays confirmed');
select is(tests.w(tests.beto(), 'plan_day', '{"day":"2026-12-22","rest":true}') ->> 'code', 'REST_CONFIRMED', 'a rest needs none');

-- -------------------------------------------------------- the time of each
create function tests.f(p_id int, p_task uuid, p jsonb) returns jsonb language sql as $$
  select tests.w(tests.ana(), 'focus', jsonb_build_object('id', format('00000000-0000-4000-8000-0000000000%s', p_id), 'task_id', p_task,
    'started_at', (extract(epoch from '2026-12-21 09:00-05'::timestamptz) * 1000)::bigint + p_id * 1000, 'phase', 'ready', 'round', 1, 'phase_min', 25, 'work_min', 25, 'rest_min', 5,
    'ends_at', (extract(epoch from '2026-12-21 09:25-05'::timestamptz) * 1000)::bigint, 'worked_sec', 0, 'revision', 0) || p) $$;
create function tests.times() returns jsonb language sql as $$ select app.run(tests.ana(), 'home', '{}') -> 'focus' -> 'by_task' $$;
select is(tests.times(), '{}'::jsonb, 'nothing worked, nothing said');
select tests.f(10, (select a from t), '{"worked_sec":600,"ended":true}');
select tests.f(11, (select a from t), '{"worked_sec":900,"ended":true}');
select tests.f(12, (select b from t), '{"worked_sec":300,"ended":true}');
select tests.f(13, (select c from t), '{"worked_sec":0,"ended":true}');
select is(tests.times(), (select jsonb_build_object(a, 1500, b, 300) from t), 'all the sessions of a task are added');
select tests.f(14, (select b from t), '{"worked_sec":120}');
select is(tests.times(), (select jsonb_build_object(a, 1500, b, 300) from t), 'the one running is counted by whoever shows it');
select tests.w(tests.ana(), 'complete', jsonb_build_object('id', (select a from t)));
select is(tests.times(), (select jsonb_build_object(b, 300) from t), 'a done one does not travel');
select is(app.run(tests.beto(), 'home', '{}') -> 'focus' -> 'by_task', '{}'::jsonb, 'nobody sees the time of another');

select * from finish();
rollback;
