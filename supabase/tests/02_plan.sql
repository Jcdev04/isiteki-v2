-- The plan: limits, positions, confirmation, rest. Today is Mon 2026-12-21.
begin;
\ir helpers/setup.psql
select * from no_plan();

create temp table t as select
  tests.task(tests.ana(), '{"title":"A"}') as a,
  tests.task(tests.ana(), '{"title":"B"}') as b,
  tests.task(tests.ana(), '{"title":"C"}') as c,
  tests.task(tests.ana(), '{"title":"D"}') as d,
  tests.task(tests.ana(), '{"title":"E","day":"2026-12-22"}') as e;

create function pg_temp.positions(p_day date) returns text language sql as $$
  select string_agg(title || position, ',' order by position)
    from public.tasks where user_id = tests.ana() and day = p_day and position is not null
$$;
create function pg_temp.plan(p_day text, p_ids uuid[], p_rest boolean default false) returns jsonb language sql as $$
  select tests.w(tests.ana(), 'plan_day', jsonb_build_object('day', p_day, 'task_ids', to_jsonb(p_ids), 'rest', p_rest))
$$;
create function pg_temp.org(p_changes jsonb) returns jsonb language sql as $$
  select tests.w(tests.ana(), 'organize', jsonb_build_object('changes', p_changes))
$$;

-- Minimums and maximums when confirming.
select is((pg_temp.plan('2026-12-22', (select array[a,b] from t))) ->> 'message', 'Para mañana hacen falta 3 tareas, o decir que mañana descansas.', 'tomorrow needs 3 tasks');
select is((pg_temp.plan('2026-12-22', '{}')) ->> 'code', 'INVALID_PLAN', 'an empty day is not a rest');
select is((pg_temp.plan('2026-12-22', (select array[a,b,c,d] from t))) ->> 'code', 'PLAN_FULL', 'more than 3 is rejected');
select is((pg_temp.plan('2026-12-22', (select array[a,b,b] from t))) ->> 'code', 'INVALID_PLAN', 'repeated tasks are rejected');
select is((pg_temp.plan('2026-12-23', (select array[a,b,c] from t))) ->> 'code', 'INVALID_PLAN', 'only today or tomorrow');
select is((pg_temp.plan('2026-12-21', '{}', true)) ->> 'code', 'INVALID_PLAN', 'rest is only for tomorrow');
select is((pg_temp.org(jsonb_build_array(jsonb_build_object('action','elegir','id',(select a from t),'day','2026-12-21')))) ->> 'code',
  'INVALID_PLAN', 'organize does not create a plan on an unconfirmed day');

-- Today with one task is fine.
select is((pg_temp.plan('2026-12-21', array[(select d from t)])) ->> 'code', 'DAY_PLANNED', 'today needs just 1');

-- Confirm tomorrow with A, B, C.
select is((pg_temp.plan('2026-12-22', (select array[a,b,c] from t))) ->> 'message',
  'Plan del martes 22 confirmado: 1. "A", 2. "B", 3. "C".', 'confirming tomorrow with three');
select is(pg_temp.positions('2026-12-22'), 'A1,B2,C3', 'positions follow the order given');
select is((select count(*)::int from public.tasks where id = (select e from t) and position is null and day = '2026-12-22'),
  1, 'a noted task of that day stays noted');
create temp table first_confirm as select confirmed_at from public.day_plans where user_id = tests.ana() and day = '2026-12-22';

-- A fourth one does not fit; noted ones have no limit.
select is((pg_temp.org(jsonb_build_array(jsonb_build_object('action','elegir','id',(select d from t),'day','2026-12-22')))) ->> 'code',
  'PLAN_FULL', 'a fourth chosen task is rejected');
select is((tests.w(tests.ana(), 'capture', '{"items":[{"title":"N1","day":"2026-12-22"},{"title":"N2","day":"2026-12-22"},{"title":"N3","day":"2026-12-22"}]}')) ->> 'ok',
  'true', 'noted tasks have no limit');

-- Completing number 1 moves the others up.
select tests.w(tests.ana(), 'complete', jsonb_build_object('id', (select a from t)));
select is(pg_temp.positions('2026-12-22'), 'B1,C2', 'completing number 1 moves the others up');

-- With two pending, undo puts it back in its place.
select tests.w(tests.ana(), 'complete', jsonb_build_object('id', (select a from t), 'done', false));
select is(pg_temp.positions('2026-12-22'), 'A1,B2,C3', 'undo with room returns to its position');

-- A, B, C chosen; finish A, choose D, undo A: A comes back noted.
select tests.w(tests.ana(), 'complete', jsonb_build_object('id', (select a from t)));
select is((pg_temp.org(jsonb_build_array(jsonb_build_object('action','elegir','id',(select d from t),'day','2026-12-22')))) -> 'changed' @>
  jsonb_build_array(jsonb_build_object('title','D','position',3)), true, 'D takes the last place');
select is((tests.w(tests.ana(), 'complete', jsonb_build_object('id', (select a from t), 'done', false))) -> 'warnings' ->> 0,
  'El plan ya tiene 3 elegidas, así que "A" volvió como anotada.', 'undo with a full plan says it came back noted');
select is(pg_temp.positions('2026-12-22'), 'B1,C2,D3', 'never 4 chosen and never repeated numbers');

-- Replace keeps the position.
select pg_temp.org(jsonb_build_array(jsonb_build_object('action','reemplazar','id',(select c from t),'new_id',(select a from t))));
select is(pg_temp.positions('2026-12-22'), 'B1,A2,D3', 'replace keeps the position');

-- Remove closes the gap.
select pg_temp.org(jsonb_build_array(jsonb_build_object('action','sacar','id',(select b from t))));
select is(pg_temp.positions('2026-12-22'), 'A1,D2', 'removing closes the gap');

-- Moving to another day leaves the task noted there.
select pg_temp.org(jsonb_build_array(jsonb_build_object('action','mover','id',(select a from t),'day','2026-12-21')));
select ok((select position is null from public.tasks where id = (select a from t)), 'moving to another day leaves it noted');
select is(pg_temp.positions('2026-12-22'), 'D1', 'and its old plan closes the gap');

-- Delete and recover: it comes back to its place.
select pg_temp.org(jsonb_build_array(jsonb_build_object('action','eliminar','id',(select d from t))));
select is(pg_temp.positions('2026-12-22'), null, 'a deleted task leaves the plan');
select is((pg_temp.org(jsonb_build_array(jsonb_build_object('action','recuperar','id',(select d from t))))) -> 'changed' -> 0 ->> 'position',
  '1', 'recovering puts it back in its place');

-- Re-planning does not move done tasks and keeps the first confirmation.
select is(pg_temp.plan('2026-12-22', (select array[b,c,e] from t)) ->> 'ok', 'true', 'the day is planned again');
select ok((select confirmed_at from public.day_plans where user_id = tests.ana() and day = '2026-12-22')
          = (select confirmed_at from first_confirm), 'the first confirmation never changes');
select tests.w(tests.ana(), 'complete', jsonb_build_object('id', (select a from t)));
select is((pg_temp.plan('2026-12-22', (select array[a,b,c] from t))) ->> 'message', '"A" ya está hecha. Elige tareas pendientes.',
  'a done task is rejected when confirming');

-- Rest for tomorrow, then choosing tasks: the record keeps the rest.
select is((tests.w(tests.beto(), 'plan_day', '{"day":"2026-12-22","rest":true}')) ->> 'code', 'REST_CONFIRMED', 'rest confirmed for tomorrow');

create temp table bt as select
  tests.task(tests.beto(), '{"title":"X"}') as x,
  tests.task(tests.beto(), '{"title":"Y"}') as y;
select is((tests.w(tests.beto(), 'organize', jsonb_build_object('changes', jsonb_build_array(
    jsonb_build_object('action','elegir','id',(select x from bt),'day','2026-12-22'))))) ->> 'ok',
  'true', 'after a rest, tasks can still be chosen');
select ok((select rest from public.day_plans where user_id = tests.beto() and day = '2026-12-22'),
  'the record keeps the rest');
select is((app.run(tests.beto(), 'day', '{"day":"2026-12-22"}')) ->> 'status', 'con_plan',
  'Today looks at the current plan');

-- plan_day does not move done tasks.
select ok((select day = '2026-12-21' and completed_at is not null from public.tasks where id = (select a from t)),
  'a done task keeps its day');

select * from finish();
rollback;
