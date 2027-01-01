-- What was finished on a day, for "Historial".
begin;
\ir helpers/setup.psql
select * from no_plan();

create function tests.titles(p jsonb) returns text language sql as
  $$ select string_agg(e ->> 'title', ', ' order by n) from jsonb_array_elements(p) with ordinality as x(e, n) $$;
create temp table x as select
  tests.task(tests.ana(), '{"title":"Atrasada","day":"2026-12-21"}') as late,
  tests.task(tests.ana(), '{"title":"Del Inbox"}') as loose,
  tests.task(tests.ana(), '{"title":"De noche","day":"2026-12-23"}') as night,
  tests.task(tests.ana(), '{"title":"Pendiente","day":"2026-12-23"}') as pending;
select tests.w(tests.ana(), 'complete', jsonb_build_object('id', id)) from x, unnest(array[late, loose, night]) id;
update public.tasks set completed_at = '2026-12-23 10:00-05' where id = (select late from x);
update public.tasks set completed_at = '2026-12-23 11:00-05' where id = (select loose from x);
update public.tasks set completed_at = '2026-12-23 23:30-05' where id = (select night from x);

select is(tests.titles(app.run(tests.ana(), 'day', '{"day":"2026-12-23","finished":true}') -> 'finished'), 'De noche, Del Inbox, Atrasada',
  'finished that day by the clock of Lima, whatever day they were for, the last one first');
select is(jsonb_array_length(app.run(tests.ana(), 'day', '{"day":"2026-12-23","finished":true}') -> 'finished')::text,
  (select e ->> 'done_count' from jsonb_array_elements(app.run(tests.ana(), 'week', '{"day":"2026-12-23"}') -> 'days') e where e ->> 'day' = '2026-12-23'),
  'as many as the week says');
select is(app.run(tests.ana(), 'day', '{"day":"2026-12-24","finished":true}') -> 'finished', '[]'::jsonb, 'nothing on the next day');
select ok(not app.run(tests.ana(), 'day', '{"day":"2026-12-23"}') ? 'finished', 'not asked, not told');
select is(app.run(tests.beto(), 'day', '{"day":"2026-12-23","finished":true}') -> 'finished', '[]'::jsonb, 'nobody sees what another one finished');

-- Several days in one question, each one with its day and its hour (spec 19).
update public.tasks set completed_at = '2026-12-17 00:10-05' where id = (select late from x);
select is((select string_agg(e ->> 'title' || ' ' || (e ->> 'done_on') || ' ' || (e ->> 'done_at'), ', ' order by n)
    from jsonb_array_elements(app.run(tests.ana(), 'day', '{"day":"2026-12-23","finished":true,"days":7}') -> 'finished') with ordinality as q(e, n)),
  'De noche 2026-12-23 23:30, Del Inbox 2026-12-23 11:00, Atrasada 2026-12-17 00:10', 'seven days, by the clock of Lima');
select is(tests.titles(app.run(tests.ana(), 'day', '{"day":"2026-12-23","finished":true,"days":6}') -> 'finished'), 'De noche, Del Inbox', 'the day before the first one stays out');
select is(tests.titles(app.run(tests.ana(), 'day', '{"day":"2026-12-23","finished":true}') -> 'finished'), 'De noche, Del Inbox', 'without "days", only that day');
select is(app.run(tests.beto(), 'day', '{"day":"2026-12-23","finished":true,"days":7}') -> 'finished', '[]'::jsonb, 'nor what another one finished in the week');

-- A mistake is corrected from there: back to what is pending, or deleted and brought back as it was.
select tests.w(tests.ana(), 'complete', jsonb_build_object('id', late, 'done', false)) from x;
select is((select completed_at is null and day = '2026-12-21' from public.tasks where id = (select late from x)), true, 'undone, it is pending again on its day');
select tests.w(tests.ana(), 'organize', jsonb_build_object('changes', jsonb_build_array(jsonb_build_object('action', 'eliminar', 'id', loose)))) from x;
select is(tests.titles(app.run(tests.ana(), 'day', '{"day":"2026-12-23","finished":true,"days":7}') -> 'finished'), 'De noche', 'neither the undone nor the deleted one is there');
select tests.w(tests.ana(), 'organize', jsonb_build_object('changes', jsonb_build_array(jsonb_build_object('action', 'recuperar', 'id', loose)))) from x;
select is(app.run(tests.ana(), 'day', '{"day":"2026-12-23","finished":true,"days":7}') -> 'finished' -> 1 ->> 'done_at', '11:00', 'brought back, it keeps its hour');

select * from finish();
rollback;
