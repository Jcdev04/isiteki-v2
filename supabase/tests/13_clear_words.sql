-- What comes back says if it rings, and messages are for a person. Today is Mon 2026-12-21, 10:00.
begin;
\ir helpers/setup.psql
select * from no_plan();
create function tests.org(p jsonb) returns jsonb language sql as
  $$ select tests.w(tests.ana(), 'organize', jsonb_build_object('changes', jsonb_build_array(p))) $$;
create function tests.done(p uuid, d boolean) returns jsonb language sql as
  $$ select tests.w(tests.ana(), 'complete', jsonb_build_object('id', p, 'done', d)) $$;
create temp table x as select
  tests.task(tests.ana(), '{"title":"Ver lo que quedó","day":"2026-12-24","start_time":"15:00"}') as rings,
  tests.task(tests.ana(), '{"title":"Callada","day":"2026-12-24","start_time":"18:00","rings":false}') as quiet,
  tests.task(tests.ana(), '{"title":"Pasada","day":"2026-12-21","start_time":"08:00"}') as past,
  tests.task(tests.ana(), '{"title":"Pronto","day":"2026-12-21","start_time":"10:30","duration_min":30}') as soon,
  tests.task(tests.ana(), '{"title":"Suelta quedó"}') as loose;
create temp table r (a jsonb);

select tests.done(rings, true) from x;
insert into r select tests.done(rings, false) from x;
select is(a ->> 'message', '"Ver lo que quedó" volvió a pendientes para el jueves 24 a las 3:00 pm.', 'undo keeps the title whole') from r;
select is(a -> 'warnings', '["\"Ver lo que quedó\" volverá a sonar el jueves 24 a las 3:00 pm."]'::jsonb, 'undo says it rings again') from r;
update r set a = (select tests.done(rings, false) from x);
select is(a -> 'warnings', '[]'::jsonb, 'one that was pending already says nothing') from r;
select tests.done(loose, true) from x;
update r set a = (select tests.done(loose, false) from x);
select is(a ->> 'message', '"Suelta quedó" volvió a pendientes en el Inbox.', 'and one of the Inbox') from r;
select tests.done(quiet, true) from x;
update r set a = (select tests.done(quiet, false) from x);
select is(a -> 'warnings', '[]'::jsonb, 'without alarm there is nothing to say') from r;
select tests.done(past, true) from x;
update r set a = (select tests.done(past, false) from x);
select is(a -> 'warnings', '[]'::jsonb, 'nor when its hour has passed') from r;
select tests.done(soon, true) from x;
update r set a = (select tests.done(soon, false) from x);
select is(jsonb_array_length(a -> 'warnings'), 2, 'within the hour it also says to open the app') from r;

select tests.org(jsonb_build_object('action', 'eliminar', 'id', rings)) from x;
update r set a = (select tests.org(jsonb_build_object('action', 'recuperar', 'id', rings)) from x);
select is(a -> 'warnings', '["\"Ver lo que quedó\" volverá a sonar el jueves 24 a las 3:00 pm."]'::jsonb, 'recovering says it rings again') from r;
select tests.org(jsonb_build_object('action', 'eliminar', 'id', rings)) from x;
select tests.task(tests.ana(), '{"title":"Ocupa","day":"2026-12-24","start_time":"15:00"}');
update r set a = (select tests.org(jsonb_build_object('action', 'recuperar', 'id', rings)) from x);
select is(a -> 'warnings', '["\"Ver lo que quedó\" volverá a sonar el jueves 24 a las 3:00 pm.", "Guardada. Ojo: \"Ver lo que quedó\" se cruza con \"Ocupa\", de 3:00 pm a 4:00 pm."]'::jsonb, 'it rings again, and says what is at that hour') from r;

select tests.done(loose, true) from x;
update r set a = (select tests.org(jsonb_build_object('action', 'mover', 'id', loose, 'place', 'later')) from x);
select is(a ->> 'message', '"Suelta quedó" ya está hecha. Para moverla o elegirla, primero devuélvela a pendientes.', 'no tool names') from r;
update r set a = (select tests.org(jsonb_build_object('action', 'elegir', 'id', quiet, 'day', '2026-12-24')) from x);
select is(a ->> 'message', 'El jueves 24 todavía no tiene plan confirmado. Primero planifica ese día y confírmalo.', 'nor here') from r;
select is(has_function_privilege('authenticated', 'app.rings_again(uuid, public.tasks)', 'execute'), false, 'the new function is closed too');
select * from finish();
rollback;
