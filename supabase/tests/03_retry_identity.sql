-- Retries never duplicate or undo; nobody reaches someone else's data.
begin;
\ir helpers/setup.psql
select * from no_plan();

-- ---------------------------------------------------------------- retries
create temp table r1 as select app.run(tests.ana(), 'capture',
  '{"request_id":"req-1","items":[{"title":"Pagar recibo","client_id":"c-1"}]}') as res;
create temp table r2 as select app.run(tests.ana(), 'capture',
  '{"request_id":"req-1","items":[{"title":"Pagar recibo","client_id":"c-1"}]}') as res;
select is((select count(*)::int from public.tasks where user_id = tests.ana() and title = 'Pagar recibo'), 1,
  'the same request twice creates one task');
select is((select res -> 'changed' from r2), (select res -> 'changed' from r1), 'the retry returns the first answer');
select is((select res ->> 'replayed' from r2), 'true', 'the retry is marked as replayed');
select is((app.run(tests.ana(), 'capture', '{"request_id":"req-1","items":[{"title":"Otra"}]}')) ->> 'code',
  'REQUEST_REUSED', 'the same request_id with other content is rejected');
select is((tests.w(tests.ana(), 'capture', '{"items":[{"title":"Pagar recibo","client_id":"c-1"}]}')) ->> 'message',
  'Esas tareas ya estaban guardadas; no se duplicó nada.', 'a repeated client_id does not duplicate');

-- A retry does not undo a later change (Claude sets 15:00, app sets 17:00, Claude retries).
create temp table bk as select tests.task(tests.ana(), '{"title":"Banco","day":"2026-12-24"}') as id;
select app.run(tests.ana(), 'organize', jsonb_build_object('request_id','req-3pm','changes',
  jsonb_build_array(jsonb_build_object('action','mover','id',(select id from bk),'start_time','15:00'))));
select tests.w(tests.ana(), 'organize', jsonb_build_object('changes',
  jsonb_build_array(jsonb_build_object('action','mover','id',(select id from bk),'start_time','17:00'))));
select app.run(tests.ana(), 'organize', jsonb_build_object('request_id','req-3pm','changes',
  jsonb_build_array(jsonb_build_object('action','mover','id',(select id from bk),'start_time','15:00'))));
select is((tests.get((select id from bk))).start_time, '17:00'::time, 'a retry does not undo a later change');

-- A capture batch with one invalid task saves none.
select is((tests.w(tests.ana(), 'capture', '{"items":[{"title":"Buena"},{"title":""}]}')) ->> 'code', 'INVALID_INPUT',
  'a batch with one invalid task is rejected');
select is((select count(*)::int from public.tasks where title = 'Buena'), 0, 'and saves none');

-- organize is all or nothing.
create temp table an as select tests.task(tests.ana(), '{"title":"Uno"}') as id;
select tests.w(tests.ana(), 'organize', jsonb_build_object('changes', jsonb_build_array(
  jsonb_build_object('action','editar','id',(select id from an),'title','Uno cambiado'),
  jsonb_build_object('action','editar','id',gen_random_uuid(),'title','No existe'))));
select is((tests.get((select id from an))).title, 'Uno', 'organize is all or nothing');

-- A write without request_id is rejected.
select is((app.run(tests.ana(), 'capture', '{"items":[{"title":"Sin id"}]}')) ->> 'code', 'INVALID_INPUT',
  'a write without request_id is rejected');

-- ---------------------------------------------------------------- identity
create temp table bt as select tests.task(tests.beto(), '{"title":"De Beto"}') as id;

select is((tests.w(tests.ana(), 'complete', jsonb_build_object('id', (select id from bt)))) ->> 'message',
          (tests.w(tests.ana(), 'complete', jsonb_build_object('id', gen_random_uuid()))) ->> 'message',
  'someone else''s task answers exactly like one that does not exist');
select ok((tests.get((select id from bt))).completed_at is null, 'and Beto''s task is untouched');
select is((tests.w(tests.ana(), 'capture', jsonb_build_object('items', jsonb_build_array(
  jsonb_build_object('title','Con área ajena','area_id', tests.area(tests.beto(), 'Trabajo')))))) ->> 'code',
  'NOT_FOUND', 'a task cannot get someone else''s area');
select is((tests.w(tests.ana(), 'organize', jsonb_build_object('changes', jsonb_build_array(
  jsonb_build_object('action','eliminar','id',(select id from an)),
  jsonb_build_object('action','eliminar','id',(select id from bt)))))) ->> 'code',
  'NOT_FOUND', 'a batch is rejected if one task is not the caller''s');
select ok((tests.get((select id from an))).deleted_at is null, 'and nothing of the batch was applied');
select is((app.run(tests.ana(), 'find', '{"text":"Beto"}')) ->> 'total', '0', 'search never shows someone else''s tasks');

-- Privileges: no direct writes, no internal functions from outside.
set local role authenticated;
select set_config('request.jwt.claims', '{"sub":"00000000-0000-0000-0000-00000000000a","role":"authenticated"}', true);
select throws_ok($$ insert into public.tasks (user_id, title) values (tests.ana(), 'directo') $$,
  '42501', null, 'the app cannot write to tables directly');
select throws_ok($$ select app.run(tests.ana(), 'summary', '{}') $$, '42501', null,
  'the app cannot call internal functions');
select throws_ok($$ select public.isiteki_mcp('isk_x', 'summary', '{}') $$, '42501', null,
  'the app cannot call the connector entry');
select is((public.isiteki('find', '{"text":"Beto"}')) ->> 'total', '0', 'the app entry uses the session identity');
select is((select count(*)::int from public.tasks where user_id = tests.beto()), 0, 'RLS hides Beto''s rows from Ana');
reset role;

set local role anon;
select throws_ok($$ select public.isiteki('summary', '{}') $$, '42501', null, 'anon cannot call the app entry');
reset role;

-- Keys: right key works, wrong/absent/revoked give null (the connector answers 401).
create temp table k as select app.issue_key(tests.ana()) as key;
select ok((select key from k) like 'isk\_%' and length((select key from k)) = 68, 'keys are isk_ + 64 hex');
select is((select count(*)::int from public.mcp_tokens where token_hash = sha256(convert_to((select key from k), 'UTF8'))),
  1, 'only the fingerprint is stored');
select is((public.isiteki_mcp((select key from k), 'whoami', '{}')) ->> 'ok', 'true', 'the right key is accepted');
select is(public.isiteki_mcp('isk_wrong', 'whoami', '{}'), null, 'a wrong key is refused');
select is(public.isiteki_mcp(null, 'whoami', '{}'), null, 'a missing key is refused');
select app.revoke_keys(tests.ana());
select is(public.isiteki_mcp((select key from k), 'whoami', '{}'), null, 'a revoked key is refused');

select * from finish();
rollback;
