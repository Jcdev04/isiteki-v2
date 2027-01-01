-- What was chosen for the day is told apart, also once it is done (spec 20).
begin;
\ir helpers/setup.psql
select * from no_plan();

select tests.at('2026-12-22 21:00:00');
create temp table x as select
  tests.task(tests.ana(), '{"title":"Uno","day":"2026-12-23"}') as one,
  tests.task(tests.ana(), '{"title":"Dos","day":"2026-12-23"}') as two,
  tests.task(tests.ana(), '{"title":"Tres","day":"2026-12-23"}') as three,
  tests.task(tests.ana(), '{"title":"Suelta","day":"2026-12-23"}') as loose;
select tests.w(tests.ana(), 'plan_day', jsonb_build_object('day', '2026-12-23', 'expected_today', '2026-12-22', 'task_ids', jsonb_build_array(two, one, three))) from x;
select tests.at('2026-12-23 09:00:00');

create function pg_temp.chosen() returns text language sql as $$
  select string_agg((e ->> 'title') || case when (e ->> 'done')::boolean then ' hecha' else '' end, ', ' order by e ->> 'title')
    from jsonb_array_elements(app.run(tests.ana(), 'home', '{}') -> 'tasks') e where (e ->> 'chosen')::boolean $$;

select is(pg_temp.chosen(), 'Dos, Tres, Uno', 'the three of the plan, and not the one that was only noted');
select tests.w(tests.ana(), 'complete', jsonb_build_object('id', id)) from x, unnest(array[two, loose]) id;
select is(pg_temp.chosen(), 'Dos hecha, Tres, Uno', 'done, it is still one of the chosen; another one that was done is not');
select tests.w(tests.ana(), 'complete', jsonb_build_object('id', two, 'done', false)) from x;
select is(pg_temp.chosen(), 'Dos, Tres, Uno', 'taken back, it is chosen again');
select tests.w(tests.ana(), 'organize', jsonb_build_object('changes', jsonb_build_array(
  jsonb_build_object('action', 'mover', 'id', three, 'place', 'day', 'day', '2026-12-24')))) from x;
select is(pg_temp.chosen(), 'Dos, Uno', 'moved to another day, it is not of today nor chosen');

-- How many the plan had, and whether the day began: what the alarm of the morning looks at.
create function pg_temp.plan() returns jsonb language sql as $$ select app.run(tests.ana(), 'home', '{}') #> '{summary,today_plan}' $$;
select is(pg_temp.plan() -> 'picked', '3'::jsonb, 'the one moved away today is still one of the three that were chosen');
select tests.w(tests.ana(), 'organize', jsonb_build_object('changes', jsonb_build_array(
  jsonb_build_object('action', 'mover', 'id', three, 'place', 'day', 'day', '2026-12-23'),
  jsonb_build_object('action', 'elegir', 'id', three, 'day', '2026-12-23', 'position', 3)))) from x;
select is(pg_temp.chosen() || ' ' || (pg_temp.plan() ->> 'picked'), 'Dos, Tres, Uno 3', 'brought back the way "Deshacer" does it, it is chosen again');
update public.tasks set completed_at = '2026-12-23 00:10-05' where id = (select loose from x);
select is(pg_temp.plan() -> 'began', 'false'::jsonb, 'finished just after midnight, the day has not begun');
update public.tasks set completed_at = '2026-12-23 06:10-05' where id = (select loose from x);
select is(pg_temp.plan() -> 'began', 'true'::jsonb, 'finished in the morning, it has');
update public.tasks set completed_at = null where id = (select loose from x);
insert into public.focus_sessions (id, user_id, started_at, phase, round, phase_min, work_min, rest_min, left_sec, worked_sec, revision)
  values (gen_random_uuid(), tests.ana(), '2026-12-22 23:00-05', 'work', 1, 25, 25, 5, 600, 0, 1);
select is(pg_temp.plan() -> 'began', 'false'::jsonb, 'a focus left paused since last night is not a day that began');
update public.focus_sessions set left_sec = null, ends_at = '2026-12-23 09:20-05' where user_id = tests.ana();
select is(pg_temp.plan() -> 'began', 'true'::jsonb, 'one that is running is');

select * from finish();
rollback;
