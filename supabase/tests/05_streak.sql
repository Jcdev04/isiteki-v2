-- The streak: alone, with a partner by invitation, and leaving.
-- Starts Mon 2026-12-21 10:00, Lima. Ana and Beto pair up; Caro is a stranger.
begin;
\ir helpers/setup.psql
select * from no_plan();

insert into auth.users (id, instance_id, aud, role, email, raw_user_meta_data)
values ('00000000-0000-0000-0000-00000000000c', '00000000-0000-0000-0000-000000000000',
        'authenticated', 'authenticated', 'caro@test.invalid', '{"name":"Caro"}');
create function tests.caro() returns uuid language sql immutable as
  $$ select '00000000-0000-0000-0000-00000000000c'::uuid $$;

create function pg_temp.streak(p uuid) returns int language sql as
  $$ select ((app.run(p, 'streak', '{}')) ->> 'streak')::int $$;
create function pg_temp.rest(p uuid, p_day text) returns jsonb language sql as
  $$ select tests.w(p, 'plan_day', jsonb_build_object('day', p_day, 'rest', true)) $$;
create function pg_temp.accept(p uuid, p_code text) returns jsonb language sql as
  $$ select app.run(p, 'accept_invite', jsonb_build_object('code', p_code)) $$;

-- ------------------------------------------------------------------ alone
select is((app.run(tests.ana(), 'streak', '{}')) ->> 'has_partner', 'false', 'without a partner it says so');
select tests.at('2026-12-21 21:00:00');
select pg_temp.rest(tests.ana(), '2026-12-22');
select is((app.run(tests.ana(), 'streak', '{}')) ->> 'message',
  'Vas 1 día planificando. Todavía no tienes compañero.', 'alone, the streak counts only her');

-- ------------------------------------------------------------- invitation
create temp table inv as select (app.run(tests.ana(), 'invite', '{}')) ->> 'invite_code' as code;
select ok((select code from inv) ~ '^[A-HJKMNP-Z2-9]{4}-[A-HJKMNP-Z2-9]{4}$', 'the code is eight easy characters');
select is((select count(*)::int from public.duo_invites
            where code_hash = sha256(convert_to(replace((select code from inv), '-', ''), 'UTF8'))), 1,
  'only the fingerprint of the code is stored');
select is((select count(*)::int from public.requests where response::text like '%' || (select code from inv) || '%'), 0,
  'the code is not kept anywhere readable');

select is((pg_temp.accept(tests.ana(), (select code from inv))) ->> 'message',
  'Ese código es tuyo. Pásaselo a otra persona.', 'nobody accepts their own code');

-- Asking for another one cancels the first.
create temp table inv2 as select (app.run(tests.ana(), 'invite', '{}')) ->> 'invite_code' as code;
select is((pg_temp.accept(tests.beto(), (select code from inv))) ->> 'message', 'Ese código no sirve. Pide otro.',
  'a new invitation cancels the previous one');
select is((pg_temp.accept(tests.beto(), 'ZZZZ-ZZZZ')) ->> 'message', 'Ese código no sirve. Pide otro.',
  'a code that never existed gives the very same message');

-- Beto accepts (lowercase, no dash): the pair exists, first day is tomorrow.
select is((pg_temp.accept(tests.beto(), lower(replace((select code from inv2), '-', '')))) ->> 'code', 'PARTNER_JOINED',
  'accepting makes the pair');
select is((pg_temp.accept(tests.beto(), (select code from inv2))) ->> 'message', 'Ana y tú ya son compañeros de racha.',
  'repeating the accept that worked answers well again');
select is((select starts_on from public.duos where user_b = tests.beto()), '2026-12-22'::date, 'the first day that counts is tomorrow');
select is((pg_temp.accept(tests.caro(), (select code from inv2))) ->> 'message', 'Ese código no sirve. Pide otro.',
  'a code works only once');
select is((app.run(tests.ana(), 'invite', '{}')) ->> 'message', 'Ya tienes compañero. Sal de esa racha primero.',
  'with a partner you cannot invite');

-- Caro invites; Beto already has a partner.
create temp table inv3 as select (app.run(tests.caro(), 'invite', '{}')) ->> 'invite_code' as code;
select is((pg_temp.accept(tests.beto(), (select code from inv3))) ->> 'message', 'Ya tienes compañero. Sal de esa racha primero.',
  'with a partner you cannot accept');
select throws_ok($$ insert into public.duos (user_a, user_b, starts_on) values (tests.caro(), tests.ana(), '2026-12-22') $$,
  '23505', null, 'the base itself refuses a second open pair');

-- Five wrong codes in an hour.
select pg_temp.accept(tests.caro(), 'AAAA-AAA2');
select pg_temp.accept(tests.caro(), 'AAAA-AAA3');
select pg_temp.accept(tests.caro(), 'AAAA-AAA4');
select pg_temp.accept(tests.caro(), 'AAAA-AAA5');
select is((pg_temp.accept(tests.caro(), 'AAAA-AAA6')) ->> 'message', 'Demasiados intentos. Prueba en una hora.',
  'five wrong codes in an hour lock the door');
select tests.at('2026-12-21 22:01:00');
select is((pg_temp.accept(tests.caro(), 'AAAA-AAA7')) ->> 'code', 'INVALID_CODE', 'an hour later she can try again');

-- An expired code does not work, with the same message as any bad code.
select tests.at('2026-12-29 10:00:00');
select is((pg_temp.accept(tests.ana(), (select code from inv3))) ->> 'message', 'Ese código no sirve. Pide otro.',
  'an expired code does not work');
select tests.at('2026-12-21 22:01:00');
-- ---------------------------------------------------------- the pair's rule
-- Accepted tonight; Ana had already confirmed tomorrow. Beto confirms at 11:59:59 pm.
select is(pg_temp.streak(tests.ana()), 0, 'a new pair starts at 0');
select tests.at('2026-12-21 23:59:59');
create temp table bt as select
  tests.task(tests.beto(), '{"title":"Secreto de Beto"}') as x, tests.task(tests.beto(), '{"title":"Y"}') as y,
  tests.task(tests.beto(), '{"title":"Z"}') as z;
select ok((tests.w(tests.beto(), 'plan_day', jsonb_build_object('day','2026-12-22','task_ids',(select jsonb_build_array(x,y,z) from bt))))
          ->> 'message' like '%¡Los dos cumplieron! Racha: 1 día.', 'when the second confirms, the answer celebrates');
select is(pg_temp.streak(tests.ana()), 1, 'it counts at that instant, at 11:59:59 pm');
select is(pg_temp.streak(tests.beto()), 1, 'and both see the same');

-- Privacy: only name, confirmed and when. Never tasks, never the rest.
select ok(not ((app.run(tests.beto(), 'streak', '{}')) -> 'partner' ? 'tomorrow_rest'), 'the partner''s rest is not shown');
select is((app.run(tests.beto(), 'streak', '{}')) -> 'days' -> 0 ->> 'partner', '9:00 pm', 'only the time of the partner');
select ok((app.run(tests.ana(), 'streak', '{}'))::text not like '%Secreto de Beto%', 'never the partner''s tasks');
select is((app.run(tests.ana(), 'find', '{"text":"Secreto"}')) ->> 'total', '0', 'a partner cannot search the other''s tasks');
select is((tests.w(tests.ana(), 'complete', jsonb_build_object('id', (select x from bt)))) ->> 'code', 'NOT_FOUND',
  'a partner cannot touch the other''s tasks');
select is((app.run(tests.caro(), 'streak', '{}')) ->> 'has_partner', 'false', 'a stranger sees nothing of the pair');
select is((app.run(tests.ana(), 'summary', '{}')) -> 'streak' ->> 'streak', '1', 'the summary carries the streak');

-- Next night: Ana confirmed, Beto not yet. The previous streak is shown.
select tests.at('2026-12-22 22:00:00');
select ok((app.run(tests.ana(), 'plan_day', '{"request_id":"r-23","day":"2026-12-23","expected_today":"2026-12-22","rest":true}')) ->> 'message' like '%falta que confirme Beto%', 'the first one is told who is missing');
select is(pg_temp.streak(tests.ana()), 1, 'while the day is open the previous streak is shown');
select is((app.run(tests.ana(), 'streak', '{}')) ->> 'message', 'Racha: 1 día. Tú ya cumpliste mañana. Beto todavía no. Quedan 5 vidas este mes.',
  'the message says how it goes');

-- Beto saw "tomorrow = the 23rd" at 11:59 pm and says yes after midnight:
-- the date changed, nothing is confirmed.
select tests.at('2026-12-23 00:00:01');
select is((tests.w(tests.beto(), 'plan_day', jsonb_build_object('day','2026-12-23','expected_today','2026-12-22',
  'task_ids',(select jsonb_build_array(y,z) from bt)))) ->> 'code', 'DATE_CHANGED',
  'a yes that arrives after midnight is not saved as a plan for today');
select is((select count(*)::int from public.day_plans where user_id = tests.beto() and day = '2026-12-23'), 0, 'and nothing was confirmed');

select ok((app.run(tests.ana(), 'plan_day', '{"request_id":"r-23","day":"2026-12-23","expected_today":"2026-12-22","rest":true}')) ->> 'message' not like '%falta que confirme%',
  'a retry after midnight does not repeat the old streak sentence');

-- Midnight: Beto plans the day itself. It organizes his day but does not count.
select tests.at('2026-12-23 00:00:00');
select is((tests.w(tests.beto(), 'plan_day', jsonb_build_object('day','2026-12-23','task_ids',(select jsonb_build_array(z) from bt)))) ->> 'code',
  'DAY_PLANNED', 'planning the same day still works');
select is(pg_temp.streak(tests.ana()), 1, 'confirming at 12:00:00 am does not count: it stays, and costs a life (spec 17)');
select is((app.run(tests.ana(), 'streak', '{}')) -> 'days' -> 1, '{"day":"2026-12-23","name":"miércoles 23","status":"salvada","me":null,"partner":null}'::jsonb,
  'a missed day never says who was missing');

-- They go on; later changes do not remove a confirmation.
select tests.at('2026-12-23 20:00:00');
select pg_temp.rest(tests.ana(), '2026-12-24');
select pg_temp.rest(tests.beto(), '2026-12-24');
select is(pg_temp.streak(tests.beto()), 2, 'the streak goes on');
select tests.at('2026-12-24 11:00:00');
select tests.w(tests.beto(), 'organize', jsonb_build_object('changes', jsonb_build_array(
  jsonb_build_object('action','eliminar','id',(select x from bt)))));
select is(pg_temp.streak(tests.beto()), 2, 'deleting tasks afterwards keeps the streak');
select is(jsonb_array_length((app.run(tests.ana(), 'streak', '{}')) -> 'days'), 4, 'days before the pair are not listed');

-- ------------------------------------------------------------------ leaving
select is((tests.w(tests.beto(), 'leave_duo', '{}')) ->> 'message',
  'Saliste de la racha con Ana. Se terminó la racha de 2 días. Puedes invitar a otra persona.', 'leaving says what ends');
select is(pg_temp.streak(tests.ana()), 0, 'leaving ends the streak for both');
select is((app.run(tests.ana(), 'streak', '{}')) ->> 'message',
  'Beto salió de la racha. Vas 0 días planificando. Todavía no tienes compañero.', 'the other one is told');
select is((tests.w(tests.beto(), 'leave_duo', '{}')) ->> 'code', 'NO_PARTNER', 'leaving twice says there is no partner');

-- The same two pair up again: a new streak from that day.
create temp table inv4 as select (app.run(tests.beto(), 'invite', '{}')) ->> 'invite_code' as code;
select is((pg_temp.accept(tests.ana(), (select code from inv4))) ->> 'code', 'PARTNER_JOINED', 'the same two can pair up again');
select is(pg_temp.streak(tests.ana()), 0, 'and it is a new streak');
select is((select count(*)::int from public.duos where ended_on is null and tests.ana() in (user_a, user_b)), 1, 'one open pair');

-- The new tables are closed to the app: no reading codes, pairs or attempts.
set local role authenticated;
select set_config('request.jwt.claims', '{"sub":"00000000-0000-0000-0000-00000000000a","role":"authenticated"}', true);
select throws_ok($$ select * from public.duos $$, '42501', null, 'the app cannot read pairs directly');
select throws_ok($$ select * from public.duo_invites $$, '42501', null, 'nor invitations');
select throws_ok($$ select * from public.duo_invite_attempts $$, '42501', null, 'nor attempts');
select throws_ok($$ select app.op_invite(tests.ana(), '{}') $$, '42501', null, 'nor call the internal functions');
reset role;

-- A plan without expected_today is refused; a retry tells the streak as it is now.
select is((app.run(tests.ana(), 'plan_day', '{"request_id":"no-exp","day":"2026-12-25","rest":true}')) ->> 'code', 'INVALID_INPUT',
  'plan_day without expected_today is refused');

-- A new person: days before the account existed are not shown as resets.
insert into auth.users (id, instance_id, aud, role, email, raw_user_meta_data)
values ('00000000-0000-0000-0000-0000000000f7', '00000000-0000-0000-0000-000000000000', 'authenticated', 'authenticated', 'nueva@test.invalid', '{"name":"Caro"}');
update public.profiles set created_at = app.instant('00000000-0000-0000-0000-0000000000f7') where id = '00000000-0000-0000-0000-0000000000f7';
select is(jsonb_array_length((app.run('00000000-0000-0000-0000-0000000000f7', 'streak', '{}')) -> 'days'), 1, 'a new person sees only tomorrow');
select is((app.run('00000000-0000-0000-0000-0000000000f7', 'streak', '{}')) #>> '{days,0,status}', 'pendiente', 'and it is pending, not a reset');

select * from finish();
rollback;
