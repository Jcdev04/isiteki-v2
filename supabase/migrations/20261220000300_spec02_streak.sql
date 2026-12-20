-- Spec 02 · Streak with a partner. Anyone with an account can be a
-- partner; the pair is made with an invitation code the person shares
-- herself (the service sends nothing). Without a partner the person sees
-- her own streak. The streak is computed from day_plans: no stored
-- counter, no nightly job.

-- ---------------------------------------------------------------------------
-- Tables
-- ---------------------------------------------------------------------------
create table public.duos (
  id          uuid primary key default gen_random_uuid(),
  user_a      uuid not null references public.profiles (id) on delete cascade,  -- who invited
  user_b      uuid not null references public.profiles (id) on delete cascade,  -- who accepted
  starts_on   date not null,          -- first day that counts
  ended_on    date,                   -- empty while it goes on
  ended_by    uuid references public.profiles (id) on delete set null,
  created_at  timestamptz not null default now(),
  check (user_a <> user_b)
);
create unique index duos_one_open_a on public.duos (user_a) where ended_on is null;
create unique index duos_one_open_b on public.duos (user_b) where ended_on is null;

-- Nobody is in two open pairs, whichever side they are on.
create or replace function app.duos_one_open()
returns trigger language plpgsql set search_path = pg_catalog, public as $$
begin
  if exists (select 1 from public.duos d
              where d.ended_on is null and d.id <> new.id
                and (new.user_a in (d.user_a, d.user_b) or new.user_b in (d.user_a, d.user_b))) then
    raise exception 'already in an open pair' using errcode = '23505';
  end if;
  return new;
end $$;
create trigger duos_one_open before insert on public.duos
  for each row execute function app.duos_one_open();

create table public.duo_invites (
  id            uuid primary key default gen_random_uuid(),
  inviter       uuid not null references public.profiles (id) on delete cascade,
  code_hash     bytea not null unique,     -- the code itself is never stored
  expires_at    timestamptz not null,
  accepted_by   uuid references public.profiles (id) on delete set null,
  accepted_at   timestamptz,
  cancelled_at  timestamptz,
  created_at    timestamptz not null default now()
);
create index duo_invites_inviter on public.duo_invites (inviter);

-- Wrong codes, to stop guessing: five per hour.
create table public.duo_invite_attempts (
  user_id  uuid not null references public.profiles (id) on delete cascade,
  at       timestamptz not null
);
create index duo_invite_attempts_user on public.duo_invite_attempts (user_id, at);

alter table public.duos                enable row level security;
alter table public.duo_invites         enable row level security;
alter table public.duo_invite_attempts enable row level security;
revoke all on public.duos, public.duo_invites, public.duo_invite_attempts from anon, authenticated;

-- ---------------------------------------------------------------------------
-- Who is my partner
-- ---------------------------------------------------------------------------
create or replace function app.partner_of(p_actor uuid, out partner uuid, out starts_on date)
language sql stable set search_path = pg_catalog, public as $$
  select case when d.user_a = p_actor then d.user_b else d.user_a end, d.starts_on
    from public.duos d where d.ended_on is null and p_actor in (d.user_a, d.user_b)
$$;

create or replace function app.person_name(p_user uuid)
returns text language sql stable set search_path = pg_catalog, public as $$
  select coalesce(nullif(btrim(name), ''), 'Tu compañero') from public.profiles where id = p_user
$$;

-- ---------------------------------------------------------------------------
-- The rule
-- ---------------------------------------------------------------------------

-- When a person fulfilled day D: confirmed before the midnight that starts D
-- in her own timezone. Null if she did not.
create or replace function app.fulfilled_at(p_user uuid, p_day date)
returns timestamptz language sql stable set search_path = pg_catalog, public as $$
  select dp.confirmed_at
    from public.day_plans dp join public.profiles p on p.id = dp.user_id
   where dp.user_id = p_user and dp.day = p_day
     and dp.confirmed_at < (p_day::timestamp at time zone p.timezone)
$$;

create or replace function app.all_fulfilled(p_users uuid[], p_day date)
returns boolean language sql stable set search_path = pg_catalog, app as $$
  select bool_and(app.fulfilled_at(u, p_day) is not null) from unnest(p_users) u
$$;

-- The people whose plans count for the actor's streak (the pair, or the
-- actor alone) and the first day that counts.
create or replace function app.streak_scope(p_actor uuid, out users uuid[], out first_day date)
language plpgsql stable set search_path = pg_catalog, public, app as $$
declare
  v_partner uuid;
begin
  select partner, starts_on into v_partner, first_day from app.partner_of(p_actor);
  if v_partner is not null then
    users := array[p_actor, v_partner];
    return;
  end if;
  users := array[p_actor];
  -- Alone: after leaving a pair, the count starts again the next day.
  -- Never in a pair: the first day that could be planned the night before
  -- is the day after the account was made. Earlier days are not "resets".
  select coalesce(max(d.ended_on) + 1,
                  (select (p.created_at at time zone p.timezone)::date + 1 from public.profiles p where p.id = p_actor))
    into first_day
    from public.duos d where p_actor in (d.user_a, d.user_b);
end $$;

-- Consecutive resolved days where everyone fulfilled, counting backwards.
-- Tomorrow counts as soon as everyone confirmed; until then it is still
-- open and does not break the streak.
create or replace function app.streak_count(p_actor uuid)
returns int language plpgsql stable set search_path = pg_catalog, public, app as $$
declare
  v_users uuid[];
  v_first date;
  v_d date := app.local_now(p_actor)::date + 1;
  v_n int := 0;
begin
  select users, first_day into v_users, v_first from app.streak_scope(p_actor);
  if not app.all_fulfilled(v_users, v_d) then
    v_d := v_d - 1;
  end if;
  while v_d >= v_first and v_n < 3660 and app.all_fulfilled(v_users, v_d) loop
    v_n := v_n + 1;
    v_d := v_d - 1;
  end loop;
  return v_n;
end $$;

create or replace function app.fmt_days(p_n int)
returns text language sql immutable set search_path = pg_catalog as $$
  select case p_n when 1 then '1 día' else p_n || ' días' end
$$;

-- "9:42 pm" in the reader's timezone.
create or replace function app.fmt_instant(p_at timestamptz, p_tz text)
returns text language sql immutable set search_path = pg_catalog, app as $$
  select app.fmt_min(floor(extract(epoch from (p_at at time zone p_tz)::time) / 60)::int)
$$;

-- What plan_day adds to its message after a first confirmation.
create or replace function app.pair_note(p_actor uuid, p_day date)
returns text language plpgsql stable set search_path = pg_catalog, public, app as $$
declare
  v_partner uuid;
  v_start date;
begin
  select partner, starts_on into v_partner, v_start from app.partner_of(p_actor);
  if v_partner is null or p_day < v_start or app.fulfilled_at(p_actor, p_day) is null then
    return '';
  end if;
  if app.fulfilled_at(v_partner, p_day) is not null then
    return format(' ¡Los dos cumplieron! Racha: %s.', app.fmt_days(app.streak_count(p_actor)));
  end if;
  if p_day <= app.local_now(p_actor)::date then
    return '';   -- that day is already resolved
  end if;
  return format(' Para la racha falta que confirme %s.', app.person_name(v_partner));
end $$;

-- What is added to an answer at the moment it is given, never stored: a
-- retry of plan_day must tell the streak as it is now, not as it was.
create or replace function app.live(p_actor uuid, p_op text, p_args jsonb, p_response jsonb)
returns jsonb language plpgsql stable set search_path = pg_catalog, public, app as $$
begin
  if p_op = 'plan_day' and (p_response ->> 'ok')::boolean then
    return p_response || jsonb_build_object('message',
      (p_response ->> 'message') || app.pair_note(p_actor, (p_args ->> 'day')::date));
  end if;
  return p_response;
end $$;

create or replace function app.op_streak(p_actor uuid, p_args jsonb)
returns jsonb language plpgsql stable set search_path = pg_catalog, public, app as $$
declare
  v_partner uuid;
  v_users uuid[];
  v_first date;
  v_name text;
  v_tz text;
  v_today date := app.local_now(p_actor)::date;
  v_n int := app.streak_count(p_actor);
  v_d date;
  v_me timestamptz;
  v_other timestamptz;
  v_status text;
  v_days jsonb := '[]';
  v_left text;
  v_message text;
begin
  select partner into v_partner from app.partner_of(p_actor);
  select users, first_day into v_users, v_first from app.streak_scope(p_actor);
  select timezone into v_tz from public.profiles where id = p_actor;
  v_name := app.person_name(v_partner);

  -- The last seven dates: the day that was planned, not the night it was
  -- confirmed. A reset day never says who was missing.
  for i in 0..6 loop
    v_d := v_today + 1 - i;
    exit when v_d < v_first;
    v_me := app.fulfilled_at(p_actor, v_d);
    v_other := app.fulfilled_at(v_partner, v_d);
    v_status := case when app.all_fulfilled(v_users, v_d) then 'cumplida'
                     when v_d > v_today then 'pendiente'
                     else 'reiniciada' end;
    v_days := v_days || jsonb_build_object(
      'day', v_d, 'name', app.fmt_day(v_d), 'status', v_status,
      'me', case when v_status <> 'reiniciada' then app.fmt_instant(v_me, v_tz) end,
      'partner', case when v_status <> 'reiniciada' then app.fmt_instant(v_other, v_tz) end);
  end loop;

  v_me := app.fulfilled_at(p_actor, v_today + 1);
  v_other := app.fulfilled_at(v_partner, v_today + 1);

  if v_partner is null then
    -- If the last partner left, say it.
    select case when d.ended_by is distinct from p_actor then app.person_name(d.ended_by) end into v_left
      from public.duos d
     where p_actor in (d.user_a, d.user_b)
     order by d.ended_on desc, d.created_at desc limit 1;
    v_message := coalesce(v_left || ' salió de la racha. ', '')
      || format('Vas %s planificando. Todavía no tienes compañero.', app.fmt_days(v_n));
  else
    v_message := format('Racha: %s. %s %s', app.fmt_days(v_n),
      case when v_me is not null then 'Tú ya cumpliste mañana.'
           else 'Te falta confirmar mañana; tienes hasta las 11:59 pm.' end,
      case when v_other is not null then v_name || ' ya confirmó.' else v_name || ' todavía no.' end);
  end if;

  return jsonb_build_object(
    'has_partner', v_partner is not null,
    'streak', v_n,
    'partner_name', case when v_partner is not null then v_name end,
    'message', v_message,
    -- Rest is private: of the partner only "confirmed" and when.
    'me', jsonb_build_object(
      'tomorrow_confirmed', v_me is not null,
      'tomorrow_confirmed_at', app.fmt_instant(v_me, v_tz),
      'tomorrow_rest', coalesce((select rest from public.day_plans
                                  where user_id = p_actor and day = v_today + 1), false)),
    'partner', case when v_partner is not null then jsonb_build_object(
      'tomorrow_confirmed', v_other is not null,
      'tomorrow_confirmed_at', app.fmt_instant(v_other, v_tz)) end,
    'days', v_days);
end $$;

-- ---------------------------------------------------------------------------
-- Invite, accept, leave. These answer with the whole response themselves
-- (ok/code/message) because a wrong code must leave a trace (the attempt)
-- instead of being undone like other rejections.
-- ---------------------------------------------------------------------------
create or replace function app.code_hash(p_code text)
returns bytea language sql immutable set search_path = pg_catalog as $$
  select sha256(convert_to(upper(regexp_replace(coalesce(p_code, ''), '[^A-Za-z0-9]', '', 'g')), 'UTF8'))
$$;

create or replace function app.op_invite(p_actor uuid, p_args jsonb)
returns jsonb language plpgsql volatile set search_path = pg_catalog, public, app, extensions as $$
declare
  v_alphabet constant text := 'ABCDEFGHJKMNPQRSTUVWXYZ23456789';   -- no 0/O, 1/I/L
  v_bytes bytea := extensions.gen_random_bytes(8);
  v_code text := '';
  v_now timestamptz := app.instant(p_actor);
begin
  if (select partner from app.partner_of(p_actor)) is not null then
    return jsonb_build_object('ok', false, 'code', 'HAS_PARTNER', 'changed', '[]'::jsonb,
      'message', 'Ya tienes compañero. Sal de esa racha primero.');
  end if;
  for i in 0..7 loop
    v_code := v_code || substr(v_alphabet, get_byte(v_bytes, i) % length(v_alphabet) + 1, 1);
  end loop;
  update public.duo_invites set cancelled_at = v_now
   where inviter = p_actor and accepted_at is null and cancelled_at is null;
  insert into public.duo_invites (inviter, code_hash, expires_at)
  values (p_actor, app.code_hash(v_code), v_now + interval '7 days');
  v_code := left(v_code, 4) || '-' || right(v_code, 4);
  return jsonb_build_object('ok', true, 'code', 'INVITE_CREATED', 'changed', '[]'::jsonb, 'warnings', '[]'::jsonb,
    'invite_code', v_code,
    'message', format('Tu código es %s. Pásaselo a tu compañero. Vale 7 días y sirve una sola vez.', v_code));
end $$;

create or replace function app.op_accept_invite(p_actor uuid, p_args jsonb)
returns jsonb language plpgsql volatile set search_path = pg_catalog, public, app as $$
declare
  v_now timestamptz := app.instant(p_actor);
  v_invite public.duo_invites;
  v_first date := app.local_now(p_actor)::date + 1;
  v_bad constant jsonb := jsonb_build_object('ok', false, 'code', 'INVALID_CODE', 'changed', '[]'::jsonb,
    'message', 'Ese código no sirve. Pide otro.');
begin
  -- Repeating an accept that already worked answers well again (a lost
  -- answer and a retry must not scare anyone). Only for that same person.
  select i.* into v_invite from public.duo_invites i
   where i.code_hash = app.code_hash(p_args ->> 'code') and i.accepted_by = p_actor
     and exists (select 1 from public.duos d
                  where d.ended_on is null and d.user_a = i.inviter and d.user_b = p_actor);
  if found then
    return jsonb_build_object('ok', true, 'code', 'PARTNER_JOINED', 'changed', '[]'::jsonb, 'warnings', '[]'::jsonb,
      'message', format('%s y tú ya son compañeros de racha.', app.person_name(v_invite.inviter)),
      'streak', app.op_streak(p_actor, '{}'));
  end if;
  if (select count(*) from public.duo_invite_attempts
       where user_id = p_actor and at > v_now - interval '1 hour') >= 5 then
    return jsonb_build_object('ok', false, 'code', 'TOO_MANY_ATTEMPTS', 'changed', '[]'::jsonb,
      'message', 'Demasiados intentos. Prueba en una hora.');
  end if;

  -- Two people with the same code: the second waits here and finds it used.
  select * into v_invite from public.duo_invites
   where code_hash = app.code_hash(p_args ->> 'code')
     and accepted_at is null and cancelled_at is null and expires_at > v_now
   for update;
  if not found then
    insert into public.duo_invite_attempts (user_id, at) values (p_actor, v_now);
    return v_bad;
  end if;
  if v_invite.inviter = p_actor then
    return jsonb_build_object('ok', false, 'code', 'OWN_CODE', 'changed', '[]'::jsonb,
      'message', 'Ese código es tuyo. Pásaselo a otra persona.');
  end if;
  if (select partner from app.partner_of(p_actor)) is not null then
    return jsonb_build_object('ok', false, 'code', 'HAS_PARTNER', 'changed', '[]'::jsonb,
      'message', 'Ya tienes compañero. Sal de esa racha primero.');
  end if;

  perform 1 from public.profiles where id = v_invite.inviter for update;
  if (select partner from app.partner_of(v_invite.inviter)) is not null then
    return v_bad;   -- the inviter found a partner meanwhile
  end if;

  insert into public.duos (user_a, user_b, starts_on) values (v_invite.inviter, p_actor, v_first);
  update public.duo_invites set accepted_by = p_actor, accepted_at = v_now where id = v_invite.id;
  update public.duo_invites set cancelled_at = v_now
   where inviter = p_actor and accepted_at is null and cancelled_at is null;

  return jsonb_build_object('ok', true, 'code', 'PARTNER_JOINED', 'changed', '[]'::jsonb, 'warnings', '[]'::jsonb,
    'message', format('Listo: %s y tú ya son compañeros de racha. El primer día que cuenta es mañana, %s.',
                      app.person_name(v_invite.inviter), app.fmt_day(v_first)),
    'streak', app.op_streak(p_actor, '{}'));
end $$;

create or replace function app.op_leave_duo(p_actor uuid, p_args jsonb)
returns jsonb language plpgsql volatile set search_path = pg_catalog, public, app as $$
declare
  v_partner uuid;
  v_n int;
begin
  select partner into v_partner from app.partner_of(p_actor);
  if v_partner is null then
    return jsonb_build_object('ok', false, 'code', 'NO_PARTNER', 'changed', '[]'::jsonb,
      'message', 'No tienes compañero de racha.');
  end if;
  v_n := app.streak_count(p_actor);
  update public.duos set ended_on = app.local_now(p_actor)::date, ended_by = p_actor
   where ended_on is null and p_actor in (user_a, user_b);
  return jsonb_build_object('ok', true, 'code', 'PARTNER_LEFT', 'changed', '[]'::jsonb, 'warnings', '[]'::jsonb,
    'message', format('Saliste de la racha con %s. Se terminó la racha de %s. Puedes invitar a otra persona.',
                      app.person_name(v_partner), app.fmt_days(v_n)));
end $$;

revoke all on all functions in schema app from public, anon, authenticated, service_role;
