-- One thing at a time: times, durations, midnight, conflicts.
begin;
\ir helpers/setup.psql
select plan(16);

-- A time without a day is rejected.
select is(tests.w(tests.ana(), 'capture', '{"items":[{"title":"Sin día","start_time":"10:00"}]}') ->> 'code',
  'INVALID_INPUT', 'a time without a day is rejected');

-- Default duration is 60.
select is((tests.get(tests.task(tests.ana(), '{"title":"Reunión","day":"2026-12-22","start_time":"11:00"}'))).duration_min,
  60::smallint, 'default duration is 60 minutes');

-- Touching tasks are fine: 10:00-11:00 next to 11:00-12:00.
select is(tests.w(tests.ana(), 'capture', '{"items":[{"title":"Antes","day":"2026-12-22","start_time":"10:00"}]}') ->> 'ok',
  'true', 'a task ending when another starts is accepted');

-- A one-minute overlap is rejected and says who is there.
select is(tests.w(tests.ana(), 'capture', '{"items":[{"title":"Cruce","day":"2026-12-22","start_time":"11:59"}]}') ->> 'code',
  'TIME_CONFLICT', 'a one-minute overlap is rejected');
select is(tests.w(tests.ana(), 'capture', '{"items":[{"title":"Cruce","day":"2026-12-22","start_time":"11:30"}]}') ->> 'message',
  '"Reunión" ocupa de 11:00 am a 12:00 pm. No se guardó ningún cambio.', 'the rejection names what is there');

-- 45 minutes is rejected; past midnight is rejected; 23:30-24:00 is fine.
select is(tests.w(tests.ana(), 'capture', '{"items":[{"title":"Corto","day":"2026-12-23","start_time":"09:00","duration_min":45}]}') ->> 'code',
  'INVALID_DURATION', '45 minutes is rejected');
select is(tests.w(tests.ana(), 'capture', '{"items":[{"title":"Tarde","day":"2026-12-23","start_time":"23:30","duration_min":60}]}') ->> 'code',
  'INVALID_DURATION', 'a stretch past midnight is rejected');
select is(tests.w(tests.ana(), 'capture', '{"items":[{"title":"Último","day":"2026-12-23","start_time":"23:30","duration_min":30}]}') ->> 'ok',
  'true', '11:30 pm to 12:00 am is accepted');

-- Moving to another day keeps the time.
create temp table ids as select
  tests.task(tests.ana(), '{"title":"Banco","day":"2026-12-24","start_time":"15:00"}') as banco,
  tests.task(tests.ana(), '{"title":"Dentista","day":"2026-12-25","start_time":"15:30"}') as dentista;
select is((tests.w(tests.ana(), 'organize', jsonb_build_object('changes', jsonb_build_array(
    jsonb_build_object('action','mover','id',(select banco from ids),'day','2026-12-26'))))) -> 'changed' -> 0 ->> 'start_time',
  '15:00', 'moving to another day keeps the time');

-- Moving to a day where the stretch is taken is rejected and names the blocker.
select is((tests.w(tests.ana(), 'organize', jsonb_build_object('changes', jsonb_build_array(
    jsonb_build_object('action','mover','id',(select banco from ids),'day','2026-12-25'))))) -> 'conflict' ->> 'title',
  'Dentista', 'moving onto a taken stretch is rejected naming the blocker');
select is((tests.get((select banco from ids))).day, '2026-12-26'::date, 'the rejected move changed nothing');

-- Back to the Inbox clears time, duration and alarm.
select tests.w(tests.ana(), 'organize', jsonb_build_object('changes', jsonb_build_array(
    jsonb_build_object('action','mover','id',(select banco from ids),'place','inbox'))));
select ok((select start_time is null and duration_min is null and rings is null and day is null
             from public.tasks where id = (select banco from ids)), 'going back to the Inbox clears the time');

-- Swapping two times in one call is accepted.
create temp table sw as select
  tests.task(tests.ana(), '{"title":"A","day":"2026-12-28","start_time":"09:00"}') as a,
  tests.task(tests.ana(), '{"title":"B","day":"2026-12-28","start_time":"10:00"}') as b;
select is((tests.w(tests.ana(), 'organize', jsonb_build_object('changes', jsonb_build_array(
    jsonb_build_object('action','mover','id',(select a from sw),'start_time','10:00'),
    jsonb_build_object('action','mover','id',(select b from sw),'start_time','09:00'))))) ->> 'ok',
  'true', 'swapping two times in one call is accepted');

-- Done tasks do not occupy their stretch.
select tests.w(tests.ana(), 'complete', jsonb_build_object('id', (select a from sw)));
select is(tests.w(tests.ana(), 'capture', '{"items":[{"title":"Encima","day":"2026-12-28","start_time":"10:00"}]}') ->> 'ok',
  'true', 'a done task does not occupy its stretch');

-- Undoing a done task whose stretch is now taken brings it back without time.
select is((tests.w(tests.ana(), 'complete', jsonb_build_object('id', (select a from sw), 'done', false))) -> 'changed' -> 0 ->> 'start_time',
  null, 'undo with the stretch taken comes back without time');

-- The database itself refuses an overlap even without the functions.
select throws_ok($$
  insert into public.tasks (user_id, title, place, day, start_time, duration_min, rings)
  values (tests.ana(), 'X', 'day', '2026-12-30', '09:00', 60, false),
         (tests.ana(), 'Y', 'day', '2026-12-30', '09:30', 60, false);
  set constraints all immediate;
$$, '23P01', null, 'the exclusion constraint refuses an overlap');

select * from finish();
rollback;
