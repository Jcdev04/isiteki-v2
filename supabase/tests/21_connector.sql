-- Spec 16: the context, what to do now, what was chosen against what was done, and the focus said in words.
begin;
\ir helpers/setup.psql
select * from no_plan();

create function tests.now_() returns jsonb language sql as $$ select app.run(tests.ana(), 'now', '{}') $$;
create function tests.review(p jsonb default '{}') returns jsonb language sql as $$ select app.run(tests.ana(), 'review', p) $$;
create function tests.day_of(p_review jsonb, p_day text) returns jsonb language sql as $$ select d from jsonb_array_elements(p_review -> 'days') d where d ->> 'day' = p_day $$;
create function tests.org(p jsonb) returns jsonb language sql as $$ select tests.w(tests.ana(), 'organize', jsonb_build_object('changes', jsonb_build_array(p))) $$;

-- The context: kept apart from the name and the antivision, and only hers.
select is(app.run(tests.ana(), 'summary', '{}') ->> 'context', '', 'nothing told yet');
select is(tests.w(tests.ana(), 'save_profile', '{"context":" Primero Tindivo. "}') ->> 'ok', 'true', 'the context is saved alone');
select is(app.run(tests.ana(), 'summary', '{}') ->> 'context', 'Primero Tindivo.', 'any chat begins with it');
select is(app.run(tests.ana(), 'profile', '{}') -> 'profile' ->> 'name', 'Ana', 'the name stays');
select tests.w(tests.ana(), 'save_profile', '{"name":"Anita"}');
select tests.w(tests.ana(), 'save_profile', '{"antivision":"Seguir igual"}');
select is(app.run(tests.ana(), 'profile', '{}') -> 'profile' ->> 'context', 'Primero Tindivo.', 'the name and the antivision do not erase it');
select is(tests.w(tests.ana(), 'save_profile', jsonb_build_object('context', repeat('a', 4001))) ->> 'code', 'INVALID_INPUT', 'too long is refused');
select is(tests.w(tests.ana(), 'save_profile', '{}') ->> 'code', 'INVALID_INPUT', 'nothing to save is refused');
select is(app.run(tests.beto(), 'summary', '{}') ->> 'context', '', 'the partner does not see it');
select ok(not (app.run(tests.ana(), 'home', '{}') -> 'profile' ? 'context'), 'the phone does not carry it');

-- What do I do now. Monday 21 Dec, 10:00.
create temp table k as select
  tests.task(tests.ana(), '{"title":"Informe","day":"2026-12-21"}') as report,
  tests.task(tests.ana(), '{"title":"Reunión","day":"2026-12-21","start_time":"11:30","duration_min":60}') as meeting,
  tests.task(tests.ana(), '{"title":"Banco","day":"2026-12-21","start_time":"09:30","duration_min":60}') as bank,
  tests.task(tests.ana(), '{"title":"Lavar","day":"2026-12-22"}') as wash,
  tests.task(tests.ana(), '{"title":"Leer","day":"2026-12-22"}') as reading,
  tests.task(tests.beto(), '{"title":"Ajena","day":"2026-12-21"}') as other;
select is(tests.now_() ->> 'now', '10:00', 'it says the hour');
select is(jsonb_array_length(tests.now_() -> 'tasks'), 3, 'what is pending today, only hers');
select is(tests.now_() -> 'happening' -> 0 ->> 'title', 'Banco', 'what was put at this moment');
select is(tests.now_() -> 'next_timed' ->> 'title', 'Reunión', 'what comes next');
select is(tests.now_() ->> 'minutes_until_next', '90', 'and how long there is until then');
select is(tests.now_() ->> 'context', 'Primero Tindivo.', 'with the context to say why');
select is(tests.now_() -> 'focus_session', 'null'::jsonb, 'no focus');
select tests.at('2026-12-21 12:45');
select is(tests.now_() -> 'next_timed', 'null'::jsonb, 'nothing else with an hour');
select is(tests.now_() -> 'minutes_until_next', 'null'::jsonb, 'and then no minutes');
select is(tests.now_() -> 'happening', '[]'::jsonb, 'and nothing at this moment');
select tests.at('2026-12-21 10:00');

-- The focus, said in words.
create temp table s as select tests.w(tests.ana(), 'focus_now', jsonb_build_object('action', 'empezar', 'task_id', (select report from k), 'minutes', 40)) as r;
select is((select r ->> 'message' from s), 'Enfoque de 40 min en "Informe". Abre Isiteki para ver el reloj en el teléfono.', 'it starts and says so');
select is(app.run(tests.ana(), 'home', '{}') -> 'focus' -> 'current' ->> 'title', 'Informe', 'the phone finds it');
select is(app.run(tests.ana(), 'home', '{}') -> 'focus' -> 'current' ->> 'phase_min', '40', 'with its length');
select tests.at('2026-12-21 10:12');
select is(tests.now_() -> 'focus_session' ->> 'worked_min', '12', 'now it says how long it has been');
select is(tests.now_() -> 'focus_session' ->> 'left_min', '28', 'and what is left');
select is(tests.w(tests.ana(), 'focus_now', jsonb_build_object('action', 'empezar', 'task_id', (select bank from k))) ->> 'message',
  'Enfoque de 25 min en "Banco". Se cerró el de "Informe", con 12 min. Abre Isiteki para ver el reloj en el teléfono.', 'one at a time, and it says which one closed');
select tests.at('2026-12-21 10:20');
select is(tests.w(tests.ana(), 'focus_now', '{"action":"terminar"}') ->> 'message', 'Enfoque terminado: 8 min en "Banco".', 'it ends with its time');
select is(app.run(tests.ana(), 'home', '{}') -> 'focus' -> 'current', 'null'::jsonb, 'the phone stops showing it');
select is(app.run(tests.ana(), 'home', '{}') -> 'focus' ->> 'today_sec', '1200', 'the time of both is kept');
select is(tests.w(tests.ana(), 'focus_now', '{"action":"terminar"}') ->> 'code', 'NOT_FOUND', 'nothing to end');
select is(tests.w(tests.ana(), 'focus_now', '{"action":"empezar","minutes":3}') ->> 'code', 'INVALID_INPUT', 'too short');
select is(tests.w(tests.ana(), 'focus_now', '{"action":"pausar"}') ->> 'code', 'INVALID_INPUT', 'an unknown action');
select is(tests.w(tests.ana(), 'focus_now', '{}') ->> 'code', 'INVALID_INPUT', 'or none');
select is(tests.w(tests.ana(), 'focus_now', jsonb_build_object('action', 'empezar', 'task_id', (select other from k))) ->> 'code', 'NOT_FOUND', 'the task of another person does not exist');
select is(tests.w(tests.ana(), 'focus_now', '{"action":"empezar"}') ->> 'message', 'Enfoque de 25 min. Abre Isiteki para ver el reloj en el teléfono.', 'without a task too');
select tests.w(tests.ana(), 'focus_now', '{"action":"terminar"}');

-- What was chosen against what was done.
select is(tests.w(tests.ana(), 'plan_day', jsonb_build_object('day', '2026-12-21', 'task_ids', jsonb_build_array((select report from k), (select bank from k), (select meeting from k)))) ->> 'ok', 'true', 'today is planned');
select tests.org(jsonb_build_object('action', 'sacar', 'id', (select meeting from k)));
select is(tests.review() ->> 'chosen_count', '2', 'taken out on the same day is a change of plan');
select tests.w(tests.ana(), 'complete', jsonb_build_object('id', (select report from k)));
select tests.org(jsonb_build_object('action', 'mover', 'id', (select bank from k), 'day', '2026-12-22'));
select is(tests.review() ->> 'chosen_count', '2', 'moved to tomorrow, it was chosen all the same');
select is(tests.day_of(tests.review(), '2026-12-21') -> 'chosen' -> 1 ->> 'title', 'Banco', 'it is still there, on its day');
select is(tests.day_of(tests.review(), '2026-12-21') -> 'chosen' -> 1 ->> 'done', 'false', 'not done');
select is(tests.day_of(tests.review(), '2026-12-21') -> 'chosen' -> 1 ->> 'now_on', '2026-12-22', 'and where it went');

-- Tomorrow, changed before it begins: only the last plan counts.
select is(tests.w(tests.ana(), 'plan_day', jsonb_build_object('day', '2026-12-22', 'task_ids', jsonb_build_array((select bank from k), (select wash from k), (select reading from k)))) ->> 'ok', 'true', 'tomorrow is planned');
select is(tests.review() -> 'tomorrow_confirmation' ->> 'confirmed', 'true', 'the review knows that tomorrow is ready');
select tests.org(jsonb_build_object('action', 'mover', 'id', (select wash from k), 'day', '2026-12-24'));
select is(jsonb_array_length(tests.review() -> 'days'), 1, 'up to today: tomorrow is not judged');
select tests.at('2026-12-22 20:00');
select tests.w(tests.ana(), 'complete', jsonb_build_object('id', (select bank from k)));
select is(jsonb_array_length(tests.day_of(tests.review(), '2026-12-22') -> 'chosen'), 2, 'moved before the day began, it does not count');
select is(tests.review() ->> 'chosen_count', '3', 'one chosen on two days is one');
select is(tests.review() ->> 'chosen_done_count', '2', 'and done once');

-- Finished uses the real clock (completed_at); here it is put by hand.
update public.tasks set completed_at = '2026-12-21 15:00-05' where id = (select report from k);
update public.tasks set completed_at = '2026-12-22 19:00-05' where id = (select bank from k);
select is(tests.review() ->> 'finished_count', '2', 'what was finished this week');
select is(tests.review() -> 'finished' -> 0 ->> 'title', 'Banco', 'the last one first');
select is(tests.review() -> 'finished' -> 1 ->> 'focus_min', '12', 'with its time in focus');
select is(tests.day_of(tests.review(), '2026-12-21') ->> 'done_count', '1', 'by day');
select is(tests.review() ->> 'focus_min', '20', 'and the focus of the week');
select is(tests.review() -> 'stuck' -> 0 ->> 'title', 'Reunión', 'what stayed behind');
select is(tests.review() -> 'stuck' -> 0 ->> 'days_late', '1', 'and for how long');
select is(tests.now_() ->> 'overdue_count', '1', 'the same in "now"');
select tests.org(jsonb_build_object('action', 'eliminar', 'id', (select bank from k)));
select is(tests.review() ->> 'chosen_count', '2', 'a deleted one is not shown');
select is(tests.review('{"day":"2026-12-14"}') ->> 'finished_count', '0', 'another week, its own');
select is(jsonb_array_length(tests.review('{"day":"2026-12-14"}') -> 'days'), 7, 'whole');
select is(tests.review('{"day":"2026-12-28"}') ->> 'code', 'INVALID_INPUT', 'a week to come has nothing to look back at');
select is(app.run(tests.beto(), 'review', '{}') ->> 'chosen_count', '0', 'the partner sees only his own');

-- Passed to tomorrow by the plan itself, without moving it first.
select tests.at('2026-12-23 09:00');
create temp table p as select tests.task(tests.beto(), '{"title":"Uno","day":"2026-12-23"}') one, tests.task(tests.beto(), '{"title":"Dos","day":"2026-12-23"}') two,
  tests.task(tests.beto(), '{"title":"Tres"}') three, tests.task(tests.beto(), '{"title":"Cuatro"}') four;
select tests.w(tests.beto(), 'plan_day', jsonb_build_object('day', '2026-12-23', 'task_ids', jsonb_build_array((select one from p), (select two from p))));
select tests.at('2026-12-23 21:00');
select is(tests.w(tests.beto(), 'plan_day', jsonb_build_object('day', '2026-12-24', 'task_ids', jsonb_build_array((select one from p), (select three from p), (select four from p)))) ->> 'ok', 'true', 'tomorrow, with one of today');
select is(app.run(tests.beto(), 'review', '{}') ->> 'chosen_count', '2', 'today it was chosen all the same');

-- A phone with its clock ahead: what Claude starts is what stays open.
select app.run(tests.beto(), 'focus', jsonb_build_object('request_id', 'ahead', 'id', gen_random_uuid(), 'started_at', (extract(epoch from app.now_of(tests.beto()) + interval '2 minutes') * 1000)::bigint,
  'phase', 'work', 'round', 1, 'phase_min', 25, 'work_min', 25, 'rest_min', 5, 'ends_at', (extract(epoch from app.now_of(tests.beto()) + interval '27 minutes') * 1000)::bigint, 'worked_sec', 0, 'revision', 0));
select is(tests.w(tests.beto(), 'focus_now', '{"action":"empezar","minutes":50}') #>> '{focus_session,left_min}', '50', 'it begins, and the other one is closed');

set local role authenticated;
select throws_ok('select * from public.day_picks', '42501', null, 'the table is not read directly');
reset role;

select * from finish();
rollback;
