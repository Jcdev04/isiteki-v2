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
  jsonb_build_object('action','elegir','id',(select bank from ids),'day','2026-12-22'))) as args;

select is((app.run(tests.ana(), 'organize', (select args from ask))) ->> 'code', 'INVALID_PLAN', 'that day has no plan yet');
select is((app.run(tests.ana(), 'organize', (select args from ask))) ->> 'code', 'INVALID_PLAN', 'and it still has none on a retry');
select tests.w(tests.ana(), 'plan_day', jsonb_build_object('day','2026-12-22','task_ids', jsonb_build_array(
  (select busy from ids), tests.task(tests.ana(), '{"title":"Otra"}'), tests.task(tests.ana(), '{"title":"Una más"}'))));
-- Three is the least and the most: one leaves so that another can enter.
select tests.w(tests.ana(), 'organize', jsonb_build_object('changes', jsonb_build_array(jsonb_build_object('action','sacar','id',(select busy from ids)))));
create temp table again as select app.run(tests.ana(), 'organize', (select args from ask)) as res;
select is((select res ->> 'ok' from again), 'true', 'once the day has a plan, the same call goes through');
select is((select res ->> 'replayed' from again), null, 'and it is not an old answer');
select is((tests.get((select bank from ids))).day, '2026-12-22'::date, 'the day was saved');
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

-- ------------------------------- a field that does not go with the action
create function tests.change(p jsonb) returns jsonb language sql as
  $$ select tests.w(tests.ana(), 'organize', jsonb_build_object('changes', jsonb_build_array(p))) $$;
create temp table f as select tests.task(tests.ana(), '{"title":"Campos"}') as id;
select is((tests.change(jsonb_build_object('action','editar','id',(select id from f),'title','Otro','start_time','15:00','day','2026-12-24'))) ->> 'message',
  'La acción "editar" no lleva: day, start_time. El día, el lugar y la hora se cambian con "mover".', 'editar refuses day and hour, and says what to use');
select is((tests.get((select id from f))).title, 'Campos', 'and changes nothing');
select is((tests.change(jsonb_build_object('action','eliminar','id',(select id from f),'fecha','2026-12-24'))) ->> 'code', 'INVALID_INPUT', 'an unknown field is refused');
select is((tests.change(jsonb_build_object('action','mover','id',(select id from f),'place','later','day','2026-12-24'))) ->> 'code', 'INVALID_INPUT', 'Para después has no day');
select is((tests.change(jsonb_build_object('action','mover','id',(select id from f),'day','2026-12-24','duration_min',60))) ->> 'ok', 'true', 'a duration without an hour is fine');
select is((tests.w(tests.ana(), 'capture', '{"items":[{"title":"Corta","duration_min":30}]}')) ->> 'ok', 'true', 'also when capturing');
select is((tests.change(jsonb_build_object('action','editar','id',(select id from f),'title','Nuevo','day',null))) ->> 'ok', 'true', 'a null that does not go asks for nothing');
select is((tests.change(jsonb_build_object('action','volar','id',(select id from f),'day','2026-12-24'))) ->> 'message',
  'Cada cambio lleva "action": editar, mover, elegir, sacar, reemplazar, eliminar o recuperar.', 'an unknown action still says which ones exist');

-- ------------------------------------------------------------------ search
select tests.task(tests.ana(), '{"title":"Banco: 50% listo","day":"2026-12-25"}');
select tests.task(tests.ana(), '{"title":"Banco del parque"}');
create function tests.total(p_op text, p_args jsonb) returns text language sql as $$ select app.run(tests.ana(), p_op, p_args) ->> 'total' $$;
select is(tests.total('find', '{"text":"%"}'), '1', '% is a letter like any other');
select is(tests.total('find', '{"text":"_"}'), '0', 'and so is _');
select is(tests.total('find', '{"text":"banco"}'), '3', 'without a day it looks everywhere');
select is(tests.total('find', '{"text":"banco","day":"2026-12-25"}'), '1', 'with a day, only that day');
select is(tests.total('inbox', '{"text":"BANCO"}'), '2', 'the Inbox can be searched');
select is(tests.total('later', '{"text":"banco"}'), '0', 'and Para después');
select is(tests.total('candidates', '{"text":"parque","day":"2026-12-22"}'), '1', 'and the candidates');
select is((app.run(tests.ana(), 'inbox', '{"cursor":"abc"}')) ->> 'code', 'INVALID_INPUT', 'a bad cursor is a clear answer');
select is((tests.w(tests.ana(), 'plan_day', '{"day":"2026-12-22","rest":true,"task_ids":"x"}')) ->> 'code', 'INVALID_INPUT', 'so is a list that is not a list');
select tests.change(jsonb_build_object('action','eliminar','id',(select id from public.tasks where user_id = tests.ana() and title = 'Banco del parque')));
select tests.change(jsonb_build_object('action','eliminar','id',(select id from public.tasks where user_id = tests.ana() and title = 'Comprar pan')));
select is((app.run(tests.ana(), 'deleted', '{}')) -> 'items' -> 0 ->> 'title', 'Comprar pan', 'the last deleted comes first, also if it is older');

-- ---------------------------------------------------------------- accounts
insert into auth.users (id, instance_id, aud, role, email, raw_user_meta_data)
values ('00000000-0000-0000-0000-00000000000c', '00000000-0000-0000-0000-000000000000', 'authenticated', 'authenticated',
        'larga@test.invalid', jsonb_build_object('name', repeat('a', 200)));
select is((select char_length(name) from public.profiles where id = '00000000-0000-0000-0000-00000000000c'), 80, 'a very long name is cut, the account is made');

select * from finish();
rollback;
