-- Spec 17: five lives a month for the pair, and small achievements.
-- Ana and Beto pair up; the nights are written straight into day_plans.
begin;
\ir helpers/setup.psql
select * from no_plan();

-- Both (or only Ana) confirmed the plan of each day at 9 pm the night before.
create function pg_temp.nights(p_from date, p_to date, p_both boolean default true) returns void language sql as $$
  insert into public.day_plans (user_id, day, confirmed_at, rest)
  select u, d::date, (d - interval '3 hours') at time zone 'America/Lima', true
    from generate_series(p_from::timestamp, p_to::timestamp, interval '1 day') d,
         unnest(case when p_both then array[tests.ana(), tests.beto()] else array[tests.ana()] end) u $$;
create function pg_temp.s(p uuid) returns jsonb language sql as $$ select app.run(p, 'streak', '{}') $$;
create function pg_temp.is_now(p_streak int, p_lives int, p_what text) returns text language sql as $$
  select is(jsonb_build_array(pg_temp.s(tests.ana()) -> 'streak', pg_temp.s(tests.ana()) -> 'lives'),
            jsonb_build_array(p_streak, p_lives), p_what) $$;

insert into public.duos (user_a, user_b, starts_on) values (tests.ana(), tests.beto(), '2027-01-02');

-- ------------------------------------------------- without a streak
select tests.at('2027-01-05 10:00:00');
select pg_temp.is_now(0, 5, 'nights without a plan before the first one cost no life');
select is(pg_temp.s(tests.ana()) ->> 'night', null, 'and there is nothing to tell');

-- ------------------------------------------------- one life a night
select pg_temp.nights('2027-01-06', '2027-01-08');          -- three together
select tests.at('2027-01-08 10:00:00');
select pg_temp.is_now(3, 5, 'three nights together');
select tests.at('2027-01-08 23:59:59');
select pg_temp.is_now(3, 5, 'while the night is open nothing is lost');
select pg_temp.nights('2027-01-09', '2027-01-09', false);   -- only Ana
select tests.at('2027-01-09 00:00:00');
select pg_temp.is_now(3, 4, 'one missing: a life goes by itself, the number stays');
select is(pg_temp.s(tests.beto()) -> 'lives', '4'::jsonb, 'the lives belong to the two');
select is(pg_temp.s(tests.ana()) ->> 'night', 'salvada', 'the morning after says it');
select ok(pg_temp.s(tests.ana()) ->> 'message' like 'Anoche faltó un plan y se usó una vida. Racha: 3 días.%Quedan 4 vidas este mes.', 'in words too');
select is(pg_temp.s(tests.ana()) -> 'days' -> 1,
  '{"day":"2027-01-09","name":"sábado 9","status":"salvada","me":null,"partner":null}'::jsonb, 'and never who was missing');
select tests.at('2027-01-10 10:00:00');
select pg_temp.is_now(3, 3, 'both missing the same night: one life, not two');
select pg_temp.nights('2027-01-11', '2027-01-11');
select tests.at('2027-01-11 10:00:00');
select pg_temp.is_now(4, 3, 'the next night together goes on from where it was');
select is(pg_temp.s(tests.ana()) ->> 'night', null, 'and last night has nothing to tell');

-- ------------------------------------------------- the last one
select tests.at('2027-01-13 10:00:00');
select pg_temp.is_now(4, 1, 'four missing: the last life');
select ok(pg_temp.s(tests.ana()) ->> 'message' like '%Queda 1 vida este mes: si falta un plan, la racha vuelve a 0.', 'it warns before the night');
select tests.at('2027-01-14 10:00:00');
select pg_temp.is_now(0, 5, 'the fifth one ends the streak; the new one has five');
select is(pg_temp.s(tests.ana()) ->> 'night', 'perdida', 'the morning after says it ended');
select ok(pg_temp.s(tests.ana()) ->> 'message' like 'Se acabaron las vidas: la racha volvió a 0. Racha: 0 días.%todavía no.', 'in words too, without lives to count');
select tests.at('2027-01-15 10:00:00');
select is(pg_temp.s(tests.ana()) ->> 'night', null, 'only the morning after');
select pg_temp.is_now(0, 5, 'and at 0 nothing else is spent');

-- ------------------------------------------------- the month
select pg_temp.nights('2027-01-29', '2027-01-30');
select tests.at('2027-01-31 10:00:00');
select pg_temp.is_now(2, 4, 'the night of the 30th cost one of January');
select tests.at('2027-02-01 10:00:00');
select pg_temp.is_now(2, 5, 'on the 1st there are five again: the night of the 31st was of January');
select tests.at('2027-02-02 10:00:00');
select pg_temp.is_now(2, 4, 'the night of the 1st is already of February');

-- ------------------------------------------------- achievements
select pg_temp.nights('2027-02-03', '2027-02-06');
select tests.at('2027-02-06 10:00:00');
select is(pg_temp.s(tests.ana()) -> 'achievements', '[{"day":"2027-01-08","days":3}]'::jsonb, 'an achievement stays after losing the streak, once');
select is(pg_temp.s(tests.ana()) -> 'next_goal', '{"days":7,"left":1}'::jsonb, 'the next one and how much is left');
select is(pg_temp.s(tests.ana()) -> 'best', '6'::jsonb, 'the best of the two');
select pg_temp.nights('2027-02-07', '2027-02-07', false);
select ok(tests.w(tests.beto(), 'plan_day', '{"day":"2027-02-07","rest":true}') ->> 'message'
  like '%¡Los dos cumplieron! Racha: 7 días. ¡Logro nuevo: 7 días juntos!', 'the one who completes it hears it at once');
select is(jsonb_array_length(pg_temp.s(tests.ana()) -> 'achievements'), 2, 'and both have it');
select tests.at('2027-02-07 09:00:00');
select ok(tests.w(tests.beto(), 'plan_day', jsonb_build_object('day', '2027-02-07', 'task_ids', jsonb_build_array(tests.task(tests.beto(), '{"title":"Hoy"}')))) ->> 'message' not like '%Logro nuevo%', 'the next day it is not new any more');
select tests.at('2027-02-06 10:00:00');
select is(app.run(tests.ana(), 'home', '{}') #>> '{summary,streak,lives}', '4', 'the app gets the lives when it opens');

-- ------------------------------------------------- a pair from before the rule
update public.duos set lives_from = '2027-02-01';
select pg_temp.is_now(5, 5, 'nights missed before the rule reset as they did then, and cost no life');
select is(pg_temp.s(tests.ana()) -> 'best', '5'::jsonb, 'what was not a streak then is not one now');

-- ------------------------------------------------- alone
select tests.w(tests.beto(), 'leave_duo', '{}');
select is(pg_temp.s(tests.ana()) -> 'lives', 'null'::jsonb, 'alone there are no lives');
select tests.at('2027-02-07 20:00:00');
select tests.w(tests.ana(), 'plan_day', '{"day":"2027-02-08","rest":true}');
select is(pg_temp.s(tests.ana()) -> 'streak', '2'::jsonb, 'alone the days are counted, from the day after leaving');
select tests.at('2027-02-09 10:00:00');
select is(pg_temp.s(tests.ana()) -> 'streak', '0'::jsonb, 'and one missing starts again');

select * from finish();
rollback;
