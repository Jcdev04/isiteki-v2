-- Times, durations, midnight, and two tasks at the same hour (kept and said, since spec 08).
begin;
\ir helpers/setup.psql
select plan(17);

-- A time without a day is rejected.
select is(tests.w(tests.ana(), 'capture', '{"items":[{"title":"Sin día","start_time":"10:00"}]}') ->> 'code',
  'INVALID_INPUT', 'a time without a day is rejected');

-- Default duration is 60.
select is((tests.get(tests.task(tests.ana(), '{"title":"Reunión","day":"2026-12-22","start_time":"11:00"}'))).duration_min,
  60::smallint, 'default duration is 60 minutes');

-- Touching tasks are fine: 10:00-11:00 next to 11:00-12:00.
select is(tests.w(tests.ana(), 'capture', '{"items":[{"title":"Antes","day":"2026-12-22","start_time":"10:00"}]}') ->> 'ok',
  'true', 'a task ending when another starts is accepted');

-- A one-minute overlap is kept, and says who is there.
select is(tests.w(tests.ana(), 'capture', '{"items":[{"title":"Cruce","day":"2026-12-22","start_time":"11:59"}]}') -> 'warnings' ->> 0,
  'Guardada. Ojo: "Cruce" se cruza con "Reunión", de 11:00 am a 12:00 pm.', 'a one-minute overlap is kept and says what is there');
select is(jsonb_array_length(tests.w(tests.ana(), 'capture', '{"items":[
    {"title":"Uno","day":"2026-12-29","start_time":"11:00","rings":false},{"title":"Dos","day":"2026-12-29","start_time":"11:30","rings":false}]}') -> 'warnings'),
  1, 'two new ones that cross are said once');

-- 45 minutes is fine, 40 is not; past midnight is rejected; 23:30-24:00 is fine.
select is(tests.w(tests.ana(), 'capture', '{"items":[{"title":"Corto","day":"2026-12-23","start_time":"09:00","duration_min":45}]}') ->> 'ok',
  'true', '45 minutes is accepted');
select is(tests.w(tests.ana(), 'capture', '{"items":[{"title":"Raro","day":"2026-12-23","start_time":"14:00","duration_min":40}]}') ->> 'code',
  'INVALID_DURATION', '40 minutes is rejected');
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

-- Moving to a day where the stretch is taken goes through and names what is there.
select is((tests.w(tests.ana(), 'organize', jsonb_build_object('changes', jsonb_build_array(
    jsonb_build_object('action','mover','id',(select banco from ids),'day','2026-12-25'))))) -> 'warnings' -> 1 #>> '{}',
  'Guardada. Ojo: "Banco" se cruza con "Dentista", de 3:30 pm a 4:30 pm.', 'moving onto a taken stretch says what is there');
select is((tests.get((select banco from ids))).day, '2026-12-25'::date, 'and it was moved');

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

-- Undoing a done task whose stretch is now taken keeps its time.
select is((tests.w(tests.ana(), 'complete', jsonb_build_object('id', (select a from sw), 'done', false))) -> 'changed' -> 0 ->> 'start_time',
  '10:00', 'undo with the stretch taken keeps the time');

-- The database itself refuses an hour without its duration.
select throws_ok($$
  insert into public.tasks (user_id, title, place, day, start_time, duration_min, rings)
  values (tests.ana(), 'X', 'day', '2026-12-30', '09:00', null, false);
$$, '23514', null, 'an hour always has its duration');

select * from finish();
rollback;
