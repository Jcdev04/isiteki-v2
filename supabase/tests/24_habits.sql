-- Habits (spec 23): what is asked each day, how it went, and that the past never moves. Monday 21 Dec 2026, 10:00 in Lima.
begin;
\ir helpers/setup.psql
select * from no_plan();

create function tests.hab(p_actor uuid, p jsonb) returns jsonb language sql as $$ select tests.w(p_actor, 'save_habit', p) $$;
create function tests.mark(p_actor uuid, p_id uuid, p_mark text, p_day date default null) returns jsonb language sql as
  $$ select tests.w(p_actor, 'mark_habit', jsonb_build_object('id', p_id, 'mark', p_mark) || case when p_day is null then '{}'::jsonb else jsonb_build_object('day', p_day) end) $$;
create function tests.see(p_actor uuid, p jsonb default '{}') returns jsonb language sql as $$ select r || coalesce((r -> 'habits') - 'days', '{}') from app.run(p_actor, 'habits', p) r $$;
create function tests.names(p_list jsonb) returns text language sql as $$ select coalesce(string_agg(x ->> 'name', ',' order by n), '') from jsonb_array_elements(p_list) with ordinality y(x, n) $$;
create function tests.pct(p_actor uuid, p_day text) returns text language sql as
  $$ select d ->> 'pct' from jsonb_array_elements(tests.see(p_actor) -> 'days') d where d ->> 'day' = p_day $$;

select is(tests.see(tests.ana()) -> 'today', '[]'::jsonb, 'nothing is made by itself');
select is(tests.see(tests.ana()) -> 'average_7', 'null'::jsonb, 'and nothing has no average');
select is((app.run(tests.ana(), 'home', '{}') -> 'habits' -> 'days')::text, '[]', 'the app gets it empty too');

-- Making them.
select is(tests.hab(tests.ana(), '{"name":"","goal":"x"}') ->> 'code', 'INVALID_INPUT', 'a name is needed');
select is(tests.hab(tests.ana(), '{"name":"Leer"}') ->> 'message', 'Falta decir cuándo está completo, en 80 letras o menos.', 'and when it is done');
select is(tests.hab(tests.ana(), '{"name":"Leer","goal":"x","days":[]}') ->> 'message', 'Elige al menos un día de la semana.', 'and one day at least');
select is(tests.hab(tests.ana(), '{"name":"Leer","goal":"x","days":[8]}') ->> 'code', 'INVALID_INPUT', 'a day that exists');
select is(tests.hab(tests.ana(), '{"name":"Leer","goal":"x","color":"red"}') ->> 'code', 'INVALID_INPUT', 'a color that exists');
select is(tests.hab(tests.ana(), '{"name":"Leer","goal":"x","remind":"soft"}') ->> 'message', 'Falta la hora del aviso.', 'a notice needs its hour');
create temp table h as select
  (tests.hab(tests.ana(), '{"name":"Leer","goal":"Leer 20 minutos","minimum":"Una página","icon":"book","color":"green"}') ->> 'id')::uuid as leer,
  (tests.hab(tests.ana(), '{"name":"Canto","goal":"15 minutos","days":[1,3,3],"icon":"👨‍👩‍👧","remind":"alarm","remind_at":"19:30"}') ->> 'id')::uuid as canto;
select is(tests.names(tests.see(tests.ana()) -> 'today'), 'Leer,Canto', 'both are of today, in the order they were made');
select is(tests.see(tests.ana()) -> 'all' -> 1 ->> 'icon', '👨‍👩‍👧', 'an emoji of several pieces comes back whole');
select is(tests.see(tests.ana()) -> 'all' -> 1 -> 'days', '[1, 3]'::jsonb, 'each day once');
select is(tests.see(tests.ana()) -> 'all' -> 1 ->> 'remind_at', '19:30', 'and its hour');
select is(tests.hab(tests.ana(), '{"name":"leer ","goal":"x"}') ->> 'message', 'Ya tienes un hábito llamado "leer".', 'two with the same name are refused');

-- Marking.
select is(tests.mark(tests.ana(), (select leer from h), 'half') ->> 'message', 'Una parte: Leer.', 'a part');
select is(tests.pct(tests.ana(), '2026-12-21'), '25', 'a part of two is a quarter');
select is(tests.mark(tests.ana(), (select leer from h), 'full') ->> 'ok', 'true', 'whole takes the place of the part');
select is(tests.pct(tests.ana(), '2026-12-21'), '50', 'one of two');
select tests.mark(tests.ana(), (select leer from h), 'full');
select is(tests.pct(tests.ana(), '2026-12-21'), '50', 'twice is the same');
select is((select count(*) from public.habit_marks where habit_id = (select leer from h)), 1::bigint, 'one mark for each day');
select is(tests.mark(tests.ana(), (select canto from h), 'none') ->> 'ok', 'true', 'taking away what was not there is nothing');
select is(tests.mark(tests.ana(), (select leer from h), 'bien') ->> 'code', 'INVALID_INPUT', 'only what is known');
select is(tests.mark(tests.ana(), (select leer from h), 'full', '2026-12-22') ->> 'code', 'INVALID_INPUT', 'never a day to come');
select is(tests.mark(tests.ana(), (select leer from h), 'full', '2026-12-20') ->> 'message', '"Leer" no toca ese día.', 'nor one before it began');
select is(tests.mark(tests.beto(), (select leer from h), 'full') ->> 'code', 'NOT_FOUND', 'nobody marks the one of someone else');
select is(tests.hab(tests.beto(), jsonb_build_object('id', (select leer from h), 'name', 'Mío')) ->> 'code', 'NOT_FOUND', 'nor changes it');
select is(tests.see(tests.beto()) -> 'all', '[]'::jsonb, 'nor sees it');

-- The example of Jesús: two whole, a part and three without a mark are 42 %; the part made whole, 50 %.
create temp table six as select i, (tests.hab(tests.beto(), jsonb_build_object('name', 'H' || i, 'goal', 'x')) ->> 'id')::uuid id from generate_series(1, 6) i;
select tests.mark(tests.beto(), id, case i when 3 then 'half' else 'full' end) from six where i <= 3;
select is(tests.pct(tests.beto(), '2026-12-21'), '42', 'two and a half of six');
select tests.mark(tests.beto(), id, 'full') from six where i = 3;
select is(tests.pct(tests.beto(), '2026-12-21'), '50', 'three of six');

-- Marked today: what changes of what it asks is for tomorrow. Its name is for all.
select is(tests.hab(tests.ana(), jsonb_build_object('id', (select leer from h), 'name', 'Lectura', 'goal', 'Leer 30 minutos')) ->> 'message',
  'Hábito guardado. Vale desde mañana, porque hoy ya está marcado.', 'it says from when');
select is(tests.see(tests.ana()) -> 'today' -> 0 ->> 'goal', 'Leer 20 minutos', 'today asks for what it asked');
select is(tests.see(tests.ana()) -> 'today' -> 0 ->> 'name', 'Lectura', 'with its new name');
select is(tests.see(tests.ana()) -> 'all' -> 0 ->> 'starts', '2026-12-22', 'the new one begins tomorrow');
-- Not marked: from today. And what was waiting for tomorrow leaves.
select tests.mark(tests.ana(), (select leer from h), 'none');
select is(tests.hab(tests.ana(), jsonb_build_object('id', (select leer from h), 'goal', 'Leer 10 minutos')) ->> 'message', 'Hábito guardado.', 'from today');
select tests.at('2026-12-22 09:00:00');
select is(tests.see(tests.ana()) -> 'today' -> 0 ->> 'goal', 'Leer 10 minutos', 'the last word counts, also the day after');
select is(tests.names(tests.see(tests.ana()) -> 'today'), 'Lectura', 'on Tuesday there is no singing');
select is(tests.mark(tests.ana(), (select canto from h), 'full') ->> 'code', 'INVALID_INPUT', 'nor can it be marked');

-- After midnight: the day before can still be marked, and a mark made without connection arrives to its own day.
select is(tests.mark(tests.ana(), (select canto from h), 'full', '2026-12-21') ->> 'ok', 'true', 'the one of yesterday');
select is(tests.pct(tests.ana(), '2026-12-21'), '50', 'counts for yesterday');
select is(tests.see(tests.ana()) ->> 'average_7', '50', 'the average is of the days that are over');

-- Archiving and bringing back: the past stays, and what was archived is not asked for.
select is(tests.hab(tests.ana(), jsonb_build_object('id', (select leer from h), 'archived', true)) ->> 'message', 'Archivado: Lectura. Lo que marcaste se conserva.', 'archived');
select is(tests.see(tests.ana()) -> 'today', '[]'::jsonb, 'today is a day of rest');
select is(tests.pct(tests.ana(), '2026-12-22'), null, 'and it is not a zero');
select is(tests.pct(tests.ana(), '2026-12-21'), '50', 'yesterday did not move');
select is(tests.names(tests.see(tests.ana(), '{"day":"2026-12-21"}') -> 'of_day'), 'Lectura,Canto', 'and still says what there was');
select is(tests.hab(tests.ana(), '{"name":"Lectura","goal":"otra"}') ->> 'ok', 'true', 'its name is free');
select is(tests.hab(tests.ana(), jsonb_build_object('id', (select leer from h), 'archived', false)) ->> 'message', 'Ya tienes un hábito llamado "Lectura".', 'and it does not come back over another one');
select tests.at('2026-12-28 09:00:00');
select is(tests.hab(tests.ana(), jsonb_build_object('id', (select leer from h), 'archived', false, 'name', 'Leer')) ->> 'message', 'Recuperado: Leer.', 'back');
select is((select count(*) from app.habits_on(tests.ana(), '2026-12-22', '2026-12-27') x where x.id = (select leer from h)), 0::bigint, 'the days it was away are not asked for');
select is(tests.names(tests.see(tests.ana()) -> 'today'), 'Leer,Canto,Lectura', 'and it is where it was');
select is(tests.pct(tests.ana(), '2026-12-24'), '0', 'a day over without marks is a zero');
select is(tests.mark(tests.ana(), (select canto from h), 'full', '2026-12-20') ->> 'code', 'INVALID_INPUT', 'a mark of more than a week is too late');

-- "Plan" is what the service knows of tomorrow, and nothing else.
create temp table p as select (tests.hab(tests.ana(), '{"name":"Plan","goal":"Dejar listo mañana","kind":"plan","icon":"calendar"}') ->> 'id')::uuid as id;
select is(tests.hab(tests.ana(), '{"name":"Plan dos","goal":"x","kind":"plan"}') ->> 'code', 'INVALID_INPUT', 'only one');
select is(tests.mark(tests.ana(), (select id from p), 'full') ->> 'message', 'Este se marca solo, cuando dejas listo mañana.', 'never by hand');
select is((select count(*) from public.day_plans where user_id = tests.ana() and day = '2026-12-29'), 0::bigint, 'nor does it confirm anything');
select is((select x ->> 'mark' from jsonb_array_elements(tests.see(tests.ana()) -> 'today') x where x ->> 'name' = 'Plan'), null, 'not planned yet');
select is(tests.w(tests.ana(), 'plan_day', '{"day":"2026-12-29","rest":true}') ->> 'ok', 'true', 'tomorrow is a rest');
select is((select x ->> 'mark' from jsonb_array_elements(tests.see(tests.ana()) -> 'today') x where x ->> 'name' = 'Plan'), 'full', 'a rest is a plan too');
select is(tests.hab(tests.ana(), jsonb_build_object('id', (select id from p), 'remind', 'soft', 'remind_at', '20:00')) ->> 'code', 'INVALID_INPUT', 'it has its own notices already');

-- The habits say nothing of the goal, the streak nor the week.
create temp table before as select app.op_week(tests.beto(), '{}') w, app.op_streak(tests.beto(), '{}') s, app.op_summary(tests.beto(), '{}') m;
select tests.hab(tests.beto(), '{"name":"Nuevo","goal":"x"}');
select tests.mark(tests.beto(), (tests.see(tests.beto()) -> 'today' -> 0 ->> 'id')::uuid, 'full');
select is((select row(w, s, m)::text from before), (select row(app.op_week(tests.beto(), '{}'), app.op_streak(tests.beto(), '{}'), app.op_summary(tests.beto(), '{}'))::text), 'nothing else moved');

-- Claude marks today and yesterday; the phone, what it kept for some days.
select is(tests.w(tests.beto(), 'mark_habit', jsonb_build_object('id', (select id from six where i = 2), 'mark', 'full', 'day', '2026-12-26', 'recent', true)) ->> 'code', 'INVALID_INPUT', 'not two days ago');
select is(tests.w(tests.beto(), 'mark_habit', jsonb_build_object('id', (select id from six where i = 2), 'mark', 'full', 'day', '2026-12-27', 'recent', true)) ->> 'ok', 'true', 'yesterday, yes');

-- The same request twice is one time, and the old days are there.
select is((select (app.run(tests.beto(), 'mark_habit', a) ->> 'ok') || (app.run(tests.beto(), 'mark_habit', a) ->> 'replayed')
  from (select jsonb_build_object('id', (select id from six where i = 1), 'mark', 'half', 'request_id', 'again') a) x), 'truetrue', 'a retry is answered, not done again');
-- A retry that comes after midnight brings the habits of the new day.
create temp table late as select jsonb_build_object('id', (select id from six where i = 4), 'mark', 'full', 'day', '2026-12-28', 'request_id', 'late') a;
select is((select app.run(tests.beto(), 'mark_habit', a) -> 'habits' -> 'today' -> 3 ->> 'mark' from late), 'full', 'marked before midnight');
select tests.at('2026-12-29 00:10:00');
select is((select app.run(tests.beto(), 'mark_habit', a) -> 'habits' -> 'today' -> 3 ->> 'mark' from late), null, 'and the new day is still empty');
select is((select response ? 'habits' from public.requests where request_id = 'late'), false, 'they are not kept with the request');
select tests.at('2026-12-28 09:00:00');

select is(tests.see(tests.beto(), '{"to":"2026-12-22"}') -> 'days' -> -1 ->> 'day', '2026-12-22', 'thirty days that end where it is asked');
select is(tests.see(tests.beto(), '{"day":"2027-01-01"}') ->> 'code', 'INVALID_INPUT', 'never the future');
select is(tests.see(tests.beto()) ->> 'first_day', '2026-12-21', 'the first day there is');

-- Nobody reads the tables from outside.
set local role authenticated;
select throws_ok('select * from public.habits', '42501', null, 'habits are not read directly');
select throws_ok('select * from public.habit_marks', '42501', null, 'nor the marks');
reset role;

select * from finish();
rollback;
