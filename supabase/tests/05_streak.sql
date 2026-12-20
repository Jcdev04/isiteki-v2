-- The streak with a partner. Starts Mon 2026-12-21 10:00, Lima.
begin;
\ir helpers/setup.psql
select * from no_plan();

create function pg_temp.streak(p uuid) returns int language sql as
  $$ select ((app.run(p, 'streak', '{}')) ->> 'streak')::int $$;
create function pg_temp.rest(p uuid, p_day text) returns jsonb language sql as
  $$ select tests.w(p, 'plan_day', jsonb_build_object('day', p_day, 'rest', true)) $$;

select is((app.run(tests.ana(), 'streak', '{}')) ->> 'has_partner', 'false', 'without a partner it says so');

select app.pair(tests.ana(), tests.beto());
select throws_ok($$ select app.pair(tests.ana(), tests.beto()) $$, null, null, 'one pair per person');
select is(pg_temp.streak(tests.ana()), 0, 'a new pair starts at 0');

-- Night of the 21st: Ana declares rest at 9:30 pm, Beto plans at 11:59:59 pm.
select tests.at('2026-12-21 21:30:00');
select ok((pg_temp.rest(tests.ana(), '2026-12-22')) ->> 'message' like '%falta que confirme Beto%',
  'the first one is told who is missing');
select is(pg_temp.streak(tests.ana()), 0, 'one alone does not count yet');
select tests.at('2026-12-21 23:59:59');
create temp table bt as select
  tests.task(tests.beto(), '{"title":"X"}') as x, tests.task(tests.beto(), '{"title":"Y"}') as y,
  tests.task(tests.beto(), '{"title":"Z"}') as z;
select ok((tests.w(tests.beto(), 'plan_day', jsonb_build_object('day','2026-12-22','task_ids',(select jsonb_build_array(x,y) from bt))))
          ->> 'message' like '%¡Los dos cumplieron! Racha: 1 día.', 'when the second confirms, the answer celebrates');
select is(pg_temp.streak(tests.ana()), 1, 'it counts at that instant, at 11:59:59 pm');
select is(pg_temp.streak(tests.beto()), 1, 'and both see the same');

-- A rest is private: the partner only sees that it was confirmed.
select ok(not ((app.run(tests.beto(), 'streak', '{}')) -> 'partner' ? 'tomorrow_rest'), 'the partner''s rest is not shown');
select is((app.run(tests.beto(), 'streak', '{}')) -> 'days' -> 0 ->> 'partner', '9:30 pm', 'only the time of the partner');
select is((app.run(tests.ana(), 'summary', '{}')) -> 'streak' ->> 'streak', '1', 'the summary carries the streak');

-- Next day: still 1. At 10 pm Ana confirmed and Beto did not: previous streak shown.
select tests.at('2026-12-22 22:00:00');
select pg_temp.rest(tests.ana(), '2026-12-23');
select is(pg_temp.streak(tests.ana()), 1, 'while the day is open the previous streak is shown');
select is((app.run(tests.ana(), 'streak', '{}')) ->> 'message', 'Racha: 1 día. Tú ya cumpliste mañana. Beto todavía no.',
  'the message says who is missing');

-- Midnight: Beto plans the day itself. It organizes his day but does not count.
select tests.at('2026-12-23 00:00:00');
select is((tests.w(tests.beto(), 'plan_day', jsonb_build_object('day','2026-12-23','task_ids',(select jsonb_build_array(z) from bt)))) ->> 'code',
  'DAY_PLANNED', 'planning the same day still works');
select is(pg_temp.streak(tests.ana()), 0, 'confirming at 12:00:00 am does not count: back to 0 for both');
select is((app.run(tests.ana(), 'streak', '{}')) -> 'days' -> 1 ->> 'status', 'reiniciada', 'that day shows as reset');

-- They start again; later changes do not remove a confirmation.
select tests.at('2026-12-23 20:00:00');
select pg_temp.rest(tests.ana(), '2026-12-24');
select pg_temp.rest(tests.beto(), '2026-12-24');
select is(pg_temp.streak(tests.beto()), 1, 'a new streak starts');
select tests.at('2026-12-24 11:00:00');
select tests.w(tests.beto(), 'organize', jsonb_build_object('changes', jsonb_build_array(
  jsonb_build_object('action','eliminar','id',(select x from bt)))));
select is(pg_temp.streak(tests.beto()), 1, 'deleting tasks afterwards keeps the streak');

-- Days before the pair existed do not count.
select is(jsonb_array_length((app.run(tests.ana(), 'streak', '{}')) -> 'days'), 4, 'days before the pair are not listed');

select * from finish();
rollback;
