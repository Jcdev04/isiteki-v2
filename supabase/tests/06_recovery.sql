-- Deleting and recovering: positions and times come back right.
begin;
\ir helpers/setup.psql
select * from no_plan();

create temp table t as select
  tests.task(tests.ana(), '{"title":"A"}') as a,
  tests.task(tests.ana(), '{"title":"B"}') as b,
  tests.task(tests.ana(), '{"title":"C"}') as c,
  tests.task(tests.ana(), '{"title":"E"}') as e;
create function pg_temp.org(p_changes jsonb) returns jsonb language sql as $$
  select tests.w(tests.ana(), 'organize', jsonb_build_object('changes', p_changes))
$$;
create function pg_temp.positions(p_day date) returns text language sql as $$
  select string_agg(title || position, ',' order by position)
    from public.tasks where user_id = tests.ana() and day = p_day and position is not null
$$;
select tests.w(tests.ana(), 'plan_day', jsonb_build_object('day','2026-12-22','task_ids',(select jsonb_build_array(a,b,e) from t)));

-- Complete a chosen one, delete it, recover it, undo it: back in the plan.
select tests.w(tests.ana(), 'complete', jsonb_build_object('id', (select a from t)));
select pg_temp.org(jsonb_build_array(jsonb_build_object('action','eliminar','id',(select a from t))));
select is((app.run(tests.ana(), 'deleted', '{}')) -> 'items' -> 0 ->> 'title', 'A', 'the deleted view finds it');
select is((app.run(tests.ana(), 'find', '{"text":"A"}')) ->> 'total', '0', 'and the normal search does not');
select pg_temp.org(jsonb_build_array(jsonb_build_object('action','recuperar','id',(select a from t))));
select is((app.run(tests.ana(), 'day', '{"day":"2026-12-22"}')) -> 'tasks' -> -1 ->> 'title', 'A',
  'recovered while done, it still shows in its day, after what is pending');
select tests.w(tests.ana(), 'complete', jsonb_build_object('id', (select a from t), 'done', false));
select is(pg_temp.positions('2026-12-22'), 'A1,B2,E3', 'undo after delete and recover returns to the plan');

-- Replacing by one that is already chosen that day is refused.
select is((pg_temp.org(jsonb_build_array(jsonb_build_object('action','reemplazar','id',(select a from t),'new_id',(select b from t))))) ->> 'code',
  'INVALID_PLAN', 'replacing by an already chosen task is refused');
select is(pg_temp.positions('2026-12-22'), 'A1,B2,E3', 'and the plan stays whole');

-- Recover a timed task while freeing its stretch in the same batch: keeps its time.
select pg_temp.org(jsonb_build_array(jsonb_build_object('action','mover','id',(select c from t),'day','2026-12-24','start_time','10:00')));
select pg_temp.org(jsonb_build_array(jsonb_build_object('action','eliminar','id',(select c from t))));
create temp table d as select tests.task(tests.ana(), '{"title":"D","day":"2026-12-24","start_time":"10:00","rings":false}') as d;
select is((pg_temp.org(jsonb_build_array(
    jsonb_build_object('action','recuperar','id',(select c from t)),
    jsonb_build_object('action','mover','id',(select d from d),'start_time','12:00')))) -> 'warnings', '["\"C\" volverá a sonar el jueves 24 a las 10:00 am."]'::jsonb,
  'recovering and freeing the stretch in one batch keeps its hour, and says it rings again');
select is((tests.get((select c from t))).start_time, '10:00'::time, 'and the recovered task keeps its time');

-- Recover onto a taken stretch: comes back with its hour, and says what is there.
select pg_temp.org(jsonb_build_array(jsonb_build_object('action','eliminar','id',(select c from t))));
select pg_temp.org(jsonb_build_array(jsonb_build_object('action','mover','id',(select d from d),'start_time','10:00')));
select is((pg_temp.org(jsonb_build_array(jsonb_build_object('action','recuperar','id',(select c from t))))) -> 'warnings' ->> 1,
  'Guardada. Ojo: "C" se cruza con "D", de 10:00 am a 11:00 am.', 'recovering onto a taken stretch says what is there');

select * from finish();
rollback;
