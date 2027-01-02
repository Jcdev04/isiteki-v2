-- Spec 08, part B: the order of a day, the week, and the reading of the app.
begin;
\ir helpers/setup.psql
select * from no_plan();

create function tests.titles(p jsonb) returns text language sql as
  $$ select string_agg(e ->> 'title', ', ' order by n) from jsonb_array_elements(p) with ordinality as x(e, n) $$;
create function tests.done(p uuid) returns jsonb language sql as
  $$ select tests.w(tests.ana(), 'complete', jsonb_build_object('id', p)) $$;

-- ------------------------------------------------- one order for every list
create temp table x as select
  tests.task(tests.ana(), '{"title":"Vieja","day":"2026-12-21"}') as old,
  tests.task(tests.ana(), '{"title":"Tarde","day":"2026-12-21","start_time":"16:00"}') as late,
  tests.task(tests.ana(), '{"title":"Temprano","day":"2026-12-21","start_time":"12:00"}') as early,
  tests.task(tests.ana(), '{"title":"Urgente","day":"2026-12-21","priority":1}') as top;
select is(tests.titles(app.run(tests.ana(), 'day', '{"day":"2026-12-21"}') -> 'tasks'), 'Urgente, Temprano, Tarde, Vieja',
  'priority, then hour, then the oldest');
select is(app.run(tests.ana(), 'summary', '{}') -> 'focus' ->> 'title', 'Urgente', 'the first of today is the first of the list');
select tests.done((select top from x));
-- The mark of done uses the real clock, not the one of the tests.
update public.tasks set completed_at = '2026-12-21 10:00-05' where id = (select top from x);
select is(tests.titles(app.run(tests.ana(), 'day', '{"day":"2026-12-21"}') -> 'tasks'), 'Temprano, Tarde, Vieja, Urgente', 'done goes last');

-- ------------------------------------------------------------------ week
select tests.task(tests.ana(), '{"title":"Domingo","day":"2026-12-27"}');
select tests.task(tests.ana(), '{"title":"Lunes que viene","day":"2026-12-28"}');
create temp table w as select app.run(tests.ana(), 'week', '{}') as r;
select is((select r ->> 'start' from w), '2026-12-21', 'the week starts on Monday');
select is((select r ->> 'end' from w), '2026-12-27', 'and ends on Sunday');
select is(jsonb_array_length((select r -> 'days' from w)), 7, 'seven days');
select is(tests.titles((select r -> 'days' -> 0 -> 'tasks' from w)), 'Temprano, Tarde, Vieja', 'a day brings only what is pending, in order');
select is(tests.titles((select r -> 'days' -> 6 -> 'tasks' from w)), 'Domingo', 'Sunday is of this week');
select is(app.run(tests.ana(), 'week', '{"day":"2026-12-27"}') ->> 'start', '2026-12-21', 'any day of the week gives that week');
select is(tests.titles(app.run(tests.ana(), 'week', '{"day":"2026-12-30"}') -> 'days' -> 0 -> 'tasks'), 'Lunes que viene', 'and the next one is another');
select is((select r -> 'days' -> 0 ->> 'done_count' from w), '1', 'what was done counts on its day');
select is(app.run(tests.ana(), 'week', '{"day":"ayer"}') ->> 'code', 'INVALID_INPUT', 'a bad date is a clear answer');

-- Done counts when it was finished, by the clock of Lima: 11:30 pm of Sunday is still Sunday.
create temp table late as select tests.task(tests.ana(),
  jsonb_build_object('title', 'De noche', 'day', '2026-12-23', 'area_id', tests.area(tests.ana(), 'Personal'))) as id;
select tests.done((select id from late));
update public.tasks set completed_at = '2026-12-27 23:30-05' where id = (select id from late);
update w set r = app.run(tests.ana(), 'week', '{}');
select is((select r -> 'days' -> 6 ->> 'done_count' from w), '1', 'late on Sunday is Sunday');
select is((select r -> 'days' -> 2 ->> 'done_count' from w), '0', 'not on the day it was noted for');
select is((select r ->> 'done_count' from w), '2', 'the total of the week');
select is((select sum((e ->> 'count')::int) from w, jsonb_array_elements(r -> 'done_by_area') e), 2::bigint, 'the areas add up to the total');
select ok((select r -> 'done_by_area' from w) @> '[{"area":"Personal","count":1},{"area":null,"count":1}]', 'without an area is one more');
select is(app.run(tests.beto(), 'week', '{}') ->> 'done_count', '0', 'nobody sees the week of another');

-- ------------------------------------------------------------------ home
create temp table inb as select tests.task(tests.ana(), '{"title":"Suelta"}') as a, tests.task(tests.ana(), '{"title":"Guardada"}') as b,
  tests.task(tests.ana(), '{"title":"Borrada"}') as c;
select tests.w(tests.ana(), 'organize', jsonb_build_object('changes', jsonb_build_array(
  jsonb_build_object('action','mover','id',(select b from inb),'place','later'),
  jsonb_build_object('action','eliminar','id',(select c from inb)))));
select tests.at('2026-12-22 09:00:00');
create temp table h as select app.run(tests.ana(), 'home', '{}') as r;
select is(tests.titles((select r -> 'tasks' from h)), 'Vieja, Tarde, Temprano, Domingo, Lunes que viene, Suelta, Guardada',
  'every pending task, wherever it is; neither the deleted nor what was done on another day');
select is((select r -> 'summary' ->> 'overdue_count' from h), '3', 'the ones of earlier days are counted');
select is((select r -> 'summary' ->> 'inbox_count' from h), '2', 'the Inbox counts what was in Para después');
select ok((select r ?& array['summary','tasks','areas','profile','alarms','week'] and r -> 'summary' ? 'streak' from h), 'all in one answer');
select is(app.run(tests.ana(), 'inbox', '{}') ->> 'total', '2', 'and the Inbox shows it');
select tests.done((select late from x));
select tests.w(tests.ana(), 'organize', jsonb_build_object('changes', jsonb_build_array(jsonb_build_object('action','mover','id',(select old from x),'day','2026-12-22'))));
select tests.done((select old from x));
select is((select string_agg(e ->> 'title', ', ') from jsonb_array_elements(app.run(tests.ana(), 'home', '{}') -> 'tasks') e where (e ->> 'done')::boolean),
  'Vieja', 'what was done of today comes too');
select is(app.run(tests.beto(), 'home', '{}') -> 'tasks', '[]'::jsonb, 'nobody else sees them');

-- The whole edit of the sheet is one request: all or nothing.
select is((tests.w(tests.ana(), 'organize', jsonb_build_object('changes', jsonb_build_array(
  jsonb_build_object('action','mover','id',(select a from inb),'place','day','day','2026-12-24','start_time','15:00','duration_min',30),
  jsonb_build_object('action','editar','id',(select a from inb),'title','Con todo','priority',2,'area_id',tests.area(tests.ana(),'Personal'),'rings',false)))))
  -> 'changed' -> 0 @> '{"title":"Con todo","priority":2,"day":"2026-12-24","start_time":"15:00","duration_min":30,"rings":false,"area":"Personal"}', true,
  'text, area, priority, day, hour, duration and alarm in one request');
select is((tests.w(tests.ana(), 'organize', jsonb_build_object('changes', jsonb_build_array(
  jsonb_build_object('action','mover','id',(select a from inb),'place','inbox','start_time',null),
  jsonb_build_object('action','editar','id',(select a from inb),'title','','duration_min',45))))) ->> 'ok', 'false', 'a part that cannot be');
select is((tests.get((select a from inb))).place, 'day', 'leaves everything as it was');

select * from finish();
rollback;
