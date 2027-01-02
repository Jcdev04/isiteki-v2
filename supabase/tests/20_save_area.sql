-- The areas are the person's: made, changed and deleted by them, and no task is lost.
begin;
\ir helpers/setup.psql
select * from no_plan();

create function tests.area_w(p_actor uuid, p jsonb) returns jsonb language sql as $$ select tests.w(p_actor, 'save_area', p) $$;
create function tests.n(p_actor uuid) returns bigint language sql as $$ select count(*) from public.areas where user_id = p_actor $$;
create temp table was as select tests.n(tests.beto()) as other, tests.area(tests.ana(), 'Trabajo') as work;

select is(tests.area_w(tests.ana(), '{"name":" Estudio ","color":"teal","icon":"book"}') ->> 'message', 'Área creada: Estudio.', 'a new one');
select is((select count(*) from jsonb_array_elements(app.run(tests.ana(), 'home', '{}') -> 'areas') a where a ->> 'name' = 'Estudio'), 1::bigint, 'the app sees it, without the spaces');
select is(tests.area_w(tests.ana(), '{"name":"ESTUDIO","color":"teal","icon":"book"}') ->> 'message', 'Ya tienes un área llamada "ESTUDIO".', 'two with the same name are refused');
select is(tests.area_w(tests.ana(), '{"name":"","color":"teal","icon":"book"}') ->> 'code', 'INVALID_INPUT', 'it needs a name');
select is(tests.area_w(tests.ana(), '{"name":"Rara","color":"red","icon":"book"}') ->> 'code', 'INVALID_INPUT', 'and one of the colors');
select is(tests.area_w(tests.ana(), '{"name":"Rara","color":"teal"}') ->> 'code', 'INVALID_INPUT', 'and an icon');

-- Another name does not take away that it is the one of work.
select is(tests.area_w(tests.ana(), jsonb_build_object('id', (select work from was), 'name', 'Empresa')) ->> 'ok', 'true', 'another name');
select is((select row(name, color, is_work)::text from public.areas where id = (select work from was)), '(Empresa,blue,t)', 'the rest stays as it was');
select is(tests.area_w(tests.ana(), jsonb_build_object('id', (select work from was), 'name', 'empresa', 'color', 'pink')) ->> 'ok', 'true', 'its own name does not get in its way');

-- No limit that is felt (spec 22): with the new colors and icons, and back in their order.
create temp table made as select tests.area_w(tests.ana(), jsonb_build_object('name', 'Nueva ' || i, 'color', c, 'icon', 'cap')) ->> 'ok' as ok
  from unnest(array['sky', 'lime', 'brown', 'fuchsia']) with ordinality x(c, i);
select is((select count(*) from made where ok = 'true'), 4::bigint, 'the four new colors');
create temp table drawn as select tests.area_w(tests.ana(), jsonb_build_object('name', 'Con ' || i, 'color', 'green', 'icon', i)) ->> 'ok' as ok
  from unnest(array['cap', 'growth', 'pulse', 'bulb', 'palette', 'music', 'people', 'star', 'plane', 'code', 'dumbbell', 'robot']) i;
select is((select count(*) from drawn where ok = 'true'), 12::bigint, 'the twelve new icons');
select is((select array_agg(a ->> 'name' order by n) from jsonb_array_elements(app.run(tests.ana(), 'home', '{}') -> 'areas') with ordinality x(a, n)),
  (select array_agg(name order by position) from public.areas where user_id = tests.ana()), 'the phone gets them all, in their order');
select ok(tests.n(tests.ana()) > 16, 'many more than six');
-- A wall far away, for a mistake that repeats.
create temp table many as select tests.area_w(tests.ana(), jsonb_build_object('name', 'Más ' || i, 'color', 'green', 'icon', 'home')) ->> 'message' as said from generate_series(1, 30) i;
select is(tests.n(tests.ana()), 30::bigint, 'never more than thirty');
select ok(exists (select 1 from many where said = 'Ya tienes 30 áreas y no caben más. Cambia o elimina una.'), 'and it says so');

-- Deleting: the tasks stay, the pending and the deleted ones.
create temp table t as select
  tests.task(tests.ana(), jsonb_build_object('title', 'Pendiente', 'area_id', (select work from was))) as pending,
  tests.task(tests.ana(), jsonb_build_object('title', 'Borrada', 'area_id', (select work from was))) as deleted;
select tests.w(tests.ana(), 'organize', jsonb_build_object('changes', jsonb_build_array(jsonb_build_object('action', 'eliminar', 'id', (select deleted from t)))));
select is(tests.area_w(tests.beto(), jsonb_build_object('id', (select work from was), 'delete', true)) ->> 'code', 'NOT_FOUND', 'nobody deletes the area of someone else');
select is(tests.area_w(tests.beto(), jsonb_build_object('id', (select work from was), 'name', 'Mía')) ->> 'code', 'NOT_FOUND', 'nor changes it');
select is(tests.area_w(tests.ana(), jsonb_build_object('id', (select work from was), 'delete', true)) ->> 'message', 'Área eliminada: empresa. Sus tareas siguen, sin área.', 'deleted');
select is((select count(*) from public.tasks x, t where x.id in (t.pending, t.deleted) and x.area_id is null), 2::bigint, 'its tasks are still there, without an area');
select is(tests.area_w(tests.ana(), '{"name":"Otra","color":"blue","icon":"coin"}') ->> 'ok', 'true', 'its place can be used again');
select is(tests.area_w(tests.ana(), '{"delete":true}') ->> 'code', 'INVALID_INPUT', 'deleting needs to say which');
select is(tests.n(tests.beto()), (select other from was), 'the areas of someone else did not change');

select * from finish();
rollback;
