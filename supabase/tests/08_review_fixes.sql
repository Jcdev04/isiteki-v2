-- Review of 22 Dec 2026: rejections can be tried again, a reused request_id
-- never loses new tasks, and an hour without a day is never dropped in silence.
begin;
\ir helpers/setup.psql
select * from no_plan();

-- ------------------------------------------- a rejection is not remembered
create temp table ids as select
  tests.task(tests.ana(), '{"title":"Dentista","day":"2026-12-24","start_time":"15:00"}') as busy,
  tests.task(tests.ana(), '{"title":"Banco","day":"2026-12-24"}') as bank;
create temp table ask as select jsonb_build_object('request_id','same-call','changes', jsonb_build_array(
  jsonb_build_object('action','mover','id',(select bank from ids),'start_time','15:00'))) as args;

select is((app.run(tests.ana(), 'organize', (select args from ask))) ->> 'code', 'TIME_CONFLICT', 'the hour is taken');
select is((app.run(tests.ana(), 'organize', (select args from ask))) ->> 'code', 'TIME_CONFLICT', 'and it still is on a retry');
select tests.w(tests.ana(), 'organize', jsonb_build_object('changes', jsonb_build_array(
  jsonb_build_object('action','mover','id',(select busy from ids),'start_time','18:00'))));
create temp table again as select app.run(tests.ana(), 'organize', (select args from ask)) as res;
select is((select res ->> 'ok' from again), 'true', 'once the hour is free, the same call goes through');
select is((select res ->> 'replayed' from again), null, 'and it is not an old answer');
select is((tests.get((select bank from ids))).start_time, '15:00'::time, 'the hour was saved');
select is((app.run(tests.ana(), 'organize', (select args from ask))) ->> 'replayed', 'true',
  'a good answer is still remembered');

-- ----------------------------- the same request_id again, after the cleaning
select app.run(tests.ana(), 'capture', '{"request_id":"req-1","items":[{"title":"Comprar pan"}]}');
update public.requests set created_at = now() - interval '8 days' where request_id = 'req-1';
create temp table late as select app.run(tests.ana(), 'capture',
  '{"request_id":"req-1","items":[{"title":"Comprar pan"}]}') as res;
select is((select count(*)::int from public.tasks where user_id = tests.ana() and title = 'Comprar pan'), 1,
  'the phone sends the same capture after more than 7 days: still one task');
select is((select res ->> 'ok' from late), 'true', 'and it is told all is well');
update public.requests set created_at = now() - interval '8 days' where request_id = 'req-1';
select app.run(tests.ana(), 'capture', '{"request_id":"req-1","items":[{"title":"Llamar a Beto"}]}');
select is((select count(*)::int from public.tasks where user_id = tests.ana() and title = 'Llamar a Beto'), 1,
  'an old request_id with a new task saves the new task');
select tests.w(tests.ana(), 'capture', '{"items":[{"title":"Igual"},{"title":"Igual"}]}');
select is((select count(*)::int from public.tasks where user_id = tests.ana() and title = 'Igual'), 2,
  'two equal tasks in one call are two tasks');

-- ------------------------------------------------- an hour needs a day
create temp table loose as select tests.task(tests.ana(), '{"title":"Suelta"}') as id;
create temp table no_day as select tests.w(tests.ana(), 'organize', jsonb_build_object('changes', jsonb_build_array(
  jsonb_build_object('action','mover','id',(select id from loose),'start_time','15:00')))) as res;
select is((select res ->> 'code' from no_day), 'INVALID_INPUT', 'an hour for an Inbox task without a day is refused');
select is((select res ->> 'message' from no_day), '"Suelta" tiene hora pero no día. Una hora necesita un día.', 'and it says why');
select is((tests.w(tests.ana(), 'organize', jsonb_build_object('changes', jsonb_build_array(
  jsonb_build_object('action','mover','id',(select id from loose),'place','later','start_time','15:00'))))) ->> 'code',
  'INVALID_INPUT', 'also when sent to Para después');
select is((tests.w(tests.ana(), 'organize', jsonb_build_object('changes', jsonb_build_array(
  jsonb_build_object('action','mover','id',(select bank from ids),'place','inbox','start_time',null))))) ->> 'ok',
  'true', 'taking the hour away on the way to the Inbox is fine');
select is((tests.w(tests.ana(), 'organize', jsonb_build_object('changes', jsonb_build_array(
  jsonb_build_object('action','mover','id',(select id from loose),'day','2026-12-24','start_time','10:00'))))) ->> 'ok',
  'true', 'with a day the hour is saved');

select * from finish();
rollback;
