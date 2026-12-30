-- Dates in Lima, reads, candidates order, the day view.
begin;
\ir helpers/setup.psql
select * from no_plan();

-- --------------------------------------------------------------- dates
select is((app.run(tests.ana(), 'summary', '{}')) ->> 'today', '2026-12-21', 'summary gives today in Lima');
select is((app.run(tests.ana(), 'summary', '{}')) ->> 'tomorrow', '2026-12-22', 'and tomorrow');
select is((app.run(tests.ana(), 'summary', '{}')) -> 'next_days' -> 3 ->> 'name', 'jueves 24', 'next days carry their names');
select is((app.run(tests.ana(), 'inbox', '{}')) ->> 'timezone', 'America/Lima', 'every read carries the timezone');

select tests.at('2026-12-21 23:59:59');
select is((app.run(tests.ana(), 'summary', '{}')) ->> 'today', '2026-12-21', '11:59:59 pm is still that day');
select tests.at('2026-12-22 00:00:00');
select is((app.run(tests.ana(), 'summary', '{}')) ->> 'today', '2026-12-22', 'midnight is already the next day');

-- Confirming "tomorrow" with a date that is already today... and yesterday.
create temp table t as select
  tests.task(tests.ana(), '{"title":"A"}') as a,
  tests.task(tests.ana(), '{"title":"B"}') as b,
  tests.task(tests.ana(), '{"title":"C"}') as c;
select is((tests.w(tests.ana(), 'plan_day', jsonb_build_object('day','2026-12-21','task_ids',(select jsonb_build_array(a,b) from t)))) ->> 'code',
  'DATE_CHANGED', 'a date that already passed is rejected with DATE_CHANGED');
select tests.at('2026-12-21 23:59:59');
select is((tests.w(tests.ana(), 'plan_day', jsonb_build_object('day','2026-12-22','task_ids',(select jsonb_build_array(a,b,c) from t)))) ->> 'code',
  'DAY_PLANNED', 'confirming at 11:59:59 pm works');
select is((select confirmed_at from public.day_plans where user_id = tests.ana() and day = '2026-12-22'),
  '2026-12-21 23:59:59-05'::timestamptz, 'the confirmation keeps the real moment');
select tests.at('2026-12-21 10:00:00');

-- --------------------------------------------------------------- reads
select tests.w(tests.ana(), 'capture', '{"items":[
  {"title":"Pasado sin área","day":"2026-12-18"},
  {"title":"Inbox viejo"},
  {"title":"Del área de trabajo"},
  {"title":"Anotada hoy","day":"2026-12-21"},
  {"title":"Futuro","day":"2026-12-30"},
  {"title":"Inbox nuevo"}]}');
update public.tasks set area_id = tests.area(tests.ana(), 'Trabajo') where title = 'Del área de trabajo';
update public.tasks set place = 'later' where title = 'Inbox viejo';

select is((select string_agg(x ->> 'title', ',' order by n) from jsonb_array_elements(
             (app.run(tests.ana(), 'candidates', '{"day":"2026-12-21"}')) -> 'items') with ordinality as y(x, n)),
  'Anotada hoy,Del área de trabajo,Pasado sin área,Inbox nuevo',
  'candidates: noted that day, work area, earlier days, rest of Inbox; never future or later');
select is((select string_agg(x ->> 'title', ',' order by n) from jsonb_array_elements(
             (app.run(tests.ana(), 'candidates', '{"day":"2026-12-26"}')) -> 'items') with ordinality as y(x, n)),
  'Pasado sin área,Anotada hoy,A,B,C,Del área de trabajo,Inbox nuevo',
  'on a Saturday the work area is not first');
select is((app.run(tests.ana(), 'inbox', '{}')) -> 'items' -> 0 ->> 'title', 'Inbox nuevo', 'the Inbox shows the newest first');
select is((app.run(tests.ana(), 'later', '{}')) ->> 'total', '1', 'Para después');
select is((app.run(tests.ana(), 'inbox', '{"limit":1}')) ->> 'next_cursor', '1', 'lists are paged with next_cursor');
select is((app.run(tests.ana(), 'find', '{"text":"area de TRABAJO"}')) -> 'items' -> 0 ->> 'title', 'Del área de trabajo',
  'search ignores accents and case');
select is((app.run(tests.ana(), 'areas', '{}')) -> 'areas' -> 0 ->> 'name', 'Trabajo', 'areas are loaded at sign-up');
select is((app.run(tests.ana(), 'areas', '{}')) -> 'areas' -> 0 ->> 'is_work', 'true', 'Trabajo is the work area');
select is((app.run(tests.ana(), 'profile', '{}')) -> 'profile' ->> 'name', 'Ana', 'profile');

-- Free slots fit the whole duration; today starts at the next half hour.
select tests.w(tests.ana(), 'capture', '{"items":[{"title":"Bloque","day":"2026-12-21","start_time":"11:00","duration_min":120}]}');
select is((app.run(tests.ana(), 'day', '{"day":"2026-12-21","duration_min":60}')) -> 'free_slots',
  '[{"start":"10:00","end":"11:00"},{"start":"13:00","end":"24:00"}]'::jsonb, 'free slots of today');
select is((app.run(tests.ana(), 'day', '{"day":"2026-12-21"}')) ->> 'status', 'sin_plan', 'the day status');

-- A done chosen task and nothing pending: ready for today.
select tests.w(tests.ana(), 'plan_day', jsonb_build_object('day','2026-12-21','task_ids',
  jsonb_build_array((select id from public.tasks where title = 'Anotada hoy'))));
select tests.w(tests.ana(), 'complete', jsonb_build_object('id', (select id from public.tasks where title = 'Anotada hoy')));
select is((app.run(tests.ana(), 'day', '{"day":"2026-12-21"}')) ->> 'status', 'listo', '"Listo por hoy"');
select is((app.run(tests.ana(), 'day', '{"day":"2026-12-21"}')) -> 'tasks' -> -1 ->> 'title', 'Anotada hoy',
  'the day still shows the done task, after what is pending');

-- Starting areas: Trabajo and Personal by default; a hand-made account can
-- bring its own list.
select is((select string_agg(name, ',' order by position) from public.areas where user_id = tests.ana()),
  'Trabajo,Personal', 'a new account starts with Trabajo and Personal');
insert into auth.users (id, instance_id, aud, role, email, raw_app_meta_data)
values ('00000000-0000-0000-0000-00000000000e', '00000000-0000-0000-0000-000000000000', 'authenticated', 'authenticated',
        'eva@test.invalid', '{"areas":[{"name":"Trabajo","color":"blue","icon":"briefcase","is_work":true},
          {"name":"Tindivo","color":"orange","icon":"rocket"},{"name":"Finanzas","color":"green","icon":"coin"},
          {"name":"Personal","color":"purple","icon":"heart"}]}');
select is((select string_agg(name || case when is_work then '*' else '' end, ',' order by position)
             from public.areas where user_id = '00000000-0000-0000-0000-00000000000e'),
  'Trabajo*,Tindivo,Finanzas,Personal', 'an account made by hand can bring its own areas');

select * from finish();
rollback;
