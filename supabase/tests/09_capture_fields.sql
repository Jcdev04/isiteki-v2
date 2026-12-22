-- Capturing: a field that does not exist is refused.
begin;
\ir helpers/setup.psql
select * from no_plan();
create function tests.cap(p jsonb) returns jsonb language sql as
  $$ select tests.w(tests.ana(), 'capture', jsonb_build_object('items', jsonb_build_array(p))) $$;
select is((tests.cap('{"title":"Pagar","fecha":"2026-12-24"}')) ->> 'message', 'Una tarea nueva no lleva: fecha.', '"fecha" is refused by name');
select is((tests.cap('{"title":"Pagar","notes":"x","rings":true}')) ->> 'code', 'INVALID_INPUT', 'and so are notes and rings');
select is((select count(*)::int from public.tasks where user_id = tests.ana()), 0, 'nothing was kept');
select is((tests.cap('{"title":"Pagar","fecha":null,"day":"2026-12-24","start_time":"15:00","duration_min":30}')) ->> 'ok', 'true', 'the known ones pass, and a null asks for nothing');
select * from finish();
rollback;