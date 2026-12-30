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

select * from finish();
rollback;
