-- Spec 02 · Streak with a partner. Any two people can be a pair; for now
-- the pair is made by hand with app.pair(a, b). The streak is computed
-- from day_plans: no stored counter, no nightly job.

create table public.duos (
  id          uuid primary key default gen_random_uuid(),
  user_a      uuid not null unique references public.profiles (id) on delete cascade,
  user_b      uuid not null unique references public.profiles (id) on delete cascade,
  starts_on   date not null,          -- first day that counts
  created_at  timestamptz not null default now(),
  check (user_a <> user_b)
);
alter table public.duos enable row level security;
revoke all on public.duos from anon, authenticated;

-- Make a pair (admin terminal only). The first day that counts is tomorrow.
create or replace function app.pair(p_a uuid, p_b uuid)
returns uuid language plpgsql volatile set search_path = pg_catalog, public, app as $$
declare
  v_id uuid;
begin
  if exists (select 1 from public.duos where p_a in (user_a, user_b) or p_b in (user_a, user_b)) then
    raise exception 'one of them already has a partner';
  end if;
  insert into public.duos (user_a, user_b, starts_on)
  values (p_a, p_b, app.local_now(p_a)::date + 1)
  returning id into v_id;
  return v_id;
end $$;

create or replace function app.unpair(p_user uuid)
returns void language sql volatile set search_path = pg_catalog, public as $$
  delete from public.duos where p_user in (user_a, user_b)
$$;

-- When a person fulfilled day D: confirmed before the midnight that starts D
-- (in their timezone). Null if they did not.
create or replace function app.fulfilled_at(p_user uuid, p_day date)
returns timestamptz language sql stable set search_path = pg_catalog, public as $$
  select dp.confirmed_at
    from public.day_plans dp join public.profiles p on p.id = dp.user_id
   where dp.user_id = p_user and dp.day = p_day
     and dp.confirmed_at < (p_day::timestamp at time zone p.timezone)
$$;

create or replace function app.partner_of(p_actor uuid, out partner uuid, out starts_on date)
language sql stable set search_path = pg_catalog, public as $$
  select case when d.user_a = p_actor then d.user_b else d.user_a end, d.starts_on
    from public.duos d where p_actor in (d.user_a, d.user_b)
$$;

-- Consecutive resolved days where both fulfilled, counting backwards.
-- Tomorrow counts as soon as both confirmed; otherwise it is still open
-- and does not break the streak.
create or replace function app.streak_count(p_actor uuid)
returns int language plpgsql stable set search_path = pg_catalog, public, app as $$
declare
  v_partner uuid;
  v_start date;
  v_d date := app.local_now(p_actor)::date + 1;
  v_n int := 0;
begin
  select partner, starts_on into v_partner, v_start from app.partner_of(p_actor);
  if v_partner is null then
    return 0;
  end if;
  if app.fulfilled_at(p_actor, v_d) is null or app.fulfilled_at(v_partner, v_d) is null then
    v_d := v_d - 1;
  end if;
  while v_d >= v_start
        and app.fulfilled_at(p_actor, v_d) is not null and app.fulfilled_at(v_partner, v_d) is not null loop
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
  v_name text;
begin
  select partner, starts_on into v_partner, v_start from app.partner_of(p_actor);
  if v_partner is null or p_day < v_start or app.fulfilled_at(p_actor, p_day) is null then
    return '';
  end if;
  select coalesce(nullif(name, ''), 'tu compañero') into v_name from public.profiles where id = v_partner;
  if app.fulfilled_at(v_partner, p_day) is not null then
    return format(' ¡Los dos cumplieron! Racha: %s.', app.fmt_days(app.streak_count(p_actor)));
  end if;
  return format(' Para la racha falta que confirme %s.', v_name);
end $$;

create or replace function app.op_streak(p_actor uuid, p_args jsonb)
returns jsonb language plpgsql stable set search_path = pg_catalog, public, app as $$
declare
  v_partner uuid;
  v_start date;
  v_name text;
  v_tz text;
  v_today date := app.local_now(p_actor)::date;
  v_n int;
  v_d date;
  v_me timestamptz;
  v_other timestamptz;
  v_days jsonb := '[]';
  v_me_tomorrow timestamptz;
  v_other_tomorrow timestamptz;
begin
  select partner, starts_on into v_partner, v_start from app.partner_of(p_actor);
  if v_partner is null then
    return jsonb_build_object('has_partner', false, 'streak', 0,
      'message', 'Todavía no tienes compañero de racha.');
  end if;
  select timezone into v_tz from public.profiles where id = p_actor;
  select coalesce(nullif(name, ''), 'Tu compañero') into v_name from public.profiles where id = v_partner;
  v_n := app.streak_count(p_actor);

  -- The last seven dates: the day that was planned, not the night it was confirmed.
  for i in 0..6 loop
    v_d := v_today + 1 - i;
    exit when v_d < v_start;
    v_me := app.fulfilled_at(p_actor, v_d);
    v_other := app.fulfilled_at(v_partner, v_d);
    v_days := v_days || jsonb_build_object(
      'day', v_d, 'name', app.fmt_day(v_d),
      'me', app.fmt_instant(v_me, v_tz),
      'partner', app.fmt_instant(v_other, v_tz),
      'status', case when v_me is not null and v_other is not null then 'cumplida'
                     when v_d > v_today then 'pendiente'
                     else 'reiniciada' end);
  end loop;

  v_me_tomorrow := app.fulfilled_at(p_actor, v_today + 1);
  v_other_tomorrow := app.fulfilled_at(v_partner, v_today + 1);

  return jsonb_build_object(
    'has_partner', true,
    'streak', v_n,
    'partner_name', v_name,
    'message', format('Racha: %s. %s %s', app.fmt_days(v_n),
      case when v_me_tomorrow is not null then 'Tú ya cumpliste mañana.'
           else 'Te falta confirmar mañana; tienes hasta las 11:59 pm.' end,
      case when v_other_tomorrow is not null then v_name || ' ya confirmó.'
           else v_name || ' todavía no.' end),
    -- Rest is private: of the partner only "confirmed" and when.
    'me', jsonb_build_object(
      'tomorrow_confirmed', v_me_tomorrow is not null,
      'tomorrow_confirmed_at', app.fmt_instant(v_me_tomorrow, v_tz),
      'tomorrow_rest', coalesce((select rest from public.day_plans
                                  where user_id = p_actor and day = v_today + 1), false)),
    'partner', jsonb_build_object(
      'tomorrow_confirmed', v_other_tomorrow is not null,
      'tomorrow_confirmed_at', app.fmt_instant(v_other_tomorrow, v_tz)),
    'days', v_days);
end $$;

revoke all on all functions in schema app from public, anon, authenticated, service_role;
