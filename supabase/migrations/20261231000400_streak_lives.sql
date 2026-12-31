-- Spec 17: the streak of a pair has 5 lives a month, and small achievements.
-- Nothing is counted at night nor stored: everything comes from the nights
-- already kept in day_plans.

-- The nights before the rule existed reset the streak, as they did then: no
-- pair loses a life, nor changes its number, on the day this arrives.
-- Empty: the rule is valid from the first day of the pair.
alter table public.duos add column lives_from date;
update public.duos set lives_from = app.local_now(user_a)::date + 1 where ended_on is null;

-- Night by night, from the first day that counts to tomorrow.
create or replace function app.streak_run(p_actor uuid) returns jsonb language plpgsql stable set search_path = pg_catalog, public, app as $$
declare
  c_lives constant int := 5;
  c_goals constant int[] := array[3, 7, 14, 30, 60, 100, 200, 365];
  v_today date := app.local_now(p_actor)::date;
  v_users uuid[];
  v_first date;
  v_from date;      -- lives count from this day; empty for someone alone, who has none
  v_month date;
  v_lives int := c_lives;
  v_n int := 0;
  v_best int := 0;
  v_status text;
  v_night text;     -- what happened last night, if a plan was missing
  v_days jsonb := '{}';
  v_got jsonb := '[]';
  v_next int;
  r record;
begin
  select users, first_day into v_users, v_first from app.streak_scope(p_actor);
  select coalesce(d.lives_from, d.starts_on) into v_from
    from public.duos d where d.ended_on is null and p_actor in (d.user_a, d.user_b);

  for r in
    select g.day::date as day, coalesce(k.people, 0) = cardinality(v_users) as done
      from generate_series(v_first::timestamp, (v_today + 1)::timestamp, interval '1 day') g(day)
      left join (select dp.day, count(*) as people
                   from public.day_plans dp join public.profiles p on p.id = dp.user_id
                  where dp.user_id = any(v_users) and dp.confirmed_at < (dp.day::timestamp at time zone p.timezone)
                  group by dp.day) k on k.day = g.day::date
     order by 1
  loop
    -- A life belongs to the month of the night, not of the day it planned.
    if date_trunc('month', r.day - 1)::date is distinct from v_month then
      v_month := date_trunc('month', r.day - 1)::date;
      v_lives := c_lives;
    end if;
    if r.done then
      v_status := 'cumplida';
      v_n := v_n + 1;
      if v_n > v_best then
        v_best := v_n;
        if v_n = any(c_goals) then v_got := v_got || jsonb_build_object('days', v_n, 'day', r.day); end if;
      end if;
    elsif r.day > v_today then
      v_status := 'pendiente';
    elsif v_n > 0 and r.day >= v_from and v_lives > 1 then
      v_status := 'salvada';
      v_lives := v_lives - 1;
    else
      -- Without a streak there is nothing to save, and no life is spent.
      v_status := 'reiniciada';
      if r.day = v_today and v_n > 0 and r.day >= v_from then v_night := 'perdida'; end if;
      v_n := 0;
      v_lives := c_lives;
    end if;
    if r.day = v_today and v_status = 'salvada' then v_night := 'salvada'; end if;
    if r.day >= v_today - 5 then v_days := v_days || jsonb_build_object(r.day::text, v_status); end if;
  end loop;

  select min(g) into v_next from unnest(c_goals) g where g > v_best;
  return jsonb_build_object('streak', v_n, 'best', v_best,
    'lives', case when v_from is not null then v_lives end,
    'lives_max', case when v_from is not null then c_lives end,
    'night', v_night, 'achievements', v_got,
    'next_goal', case when v_next is not null then jsonb_build_object('days', v_next, 'left', v_next - v_n) end,
    'days', v_days);
end $$;

create or replace function app.streak_count(p_actor uuid) returns int language sql stable set search_path = pg_catalog, app as $$
  select (app.streak_run(p_actor) ->> 'streak')::int $$;

create or replace function app.fmt_lives(p_n int) returns text language sql immutable set search_path = pg_catalog as $$
  select case p_n when 1 then 'Queda 1 vida este mes: si falta un plan, la racha vuelve a 0.' else format('Quedan %s vidas este mes.', p_n) end $$;

-- What plan_day adds to its message after a first confirmation.
create or replace function app.pair_note(p_actor uuid, p_day date)
returns text language plpgsql stable set search_path = pg_catalog, public, app as $$
declare
  v_partner uuid;
  v_start date;
  v_run jsonb;
begin
  select partner, starts_on into v_partner, v_start from app.partner_of(p_actor);
  if v_partner is null or p_day < v_start or app.fulfilled_at(p_actor, p_day) is null then
    return '';
  end if;
  if app.fulfilled_at(v_partner, p_day) is not null then
    v_run := app.streak_run(p_actor);
    return format(' ¡Los dos cumplieron! Racha: %s.', app.fmt_days((v_run ->> 'streak')::int))
      || case when v_run #>> '{achievements,-1,day}' = p_day::text
              then format(' ¡Logro nuevo: %s juntos!', app.fmt_days((v_run #>> '{achievements,-1,days}')::int)) else '' end;
  end if;
  if p_day <= app.local_now(p_actor)::date then
    return '';   -- that day is already resolved
  end if;
  return format(' Para la racha falta que confirme %s.', app.person_name(v_partner));
end $$;

create or replace function app.op_streak(p_actor uuid, p_args jsonb)
returns jsonb language plpgsql stable set search_path = pg_catalog, public, app as $$
declare
  v_partner uuid;
  v_name text;
  v_tz text;
  v_today date := app.local_now(p_actor)::date;
  v_run jsonb := app.streak_run(p_actor);
  v_n int := (v_run ->> 'streak')::int;
  v_d date;
  v_me timestamptz;
  v_other timestamptz;
  v_status text;
  v_days jsonb := '[]';
  v_left text;
  v_message text;
begin
  select partner into v_partner from app.partner_of(p_actor);
  select timezone into v_tz from public.profiles where id = p_actor;
  v_name := app.person_name(v_partner);

  -- The last seven dates: the day that was planned, not the night it was
  -- confirmed. A day that cost a life, or the streak, never says who was missing.
  for i in 0..6 loop
    v_d := v_today + 1 - i;
    v_status := v_run -> 'days' ->> v_d::text;
    exit when v_status is null;
    v_days := v_days || jsonb_build_object(
      'day', v_d, 'name', app.fmt_day(v_d), 'status', v_status,
      'me', case when v_status in ('cumplida', 'pendiente') then app.fmt_instant(app.fulfilled_at(p_actor, v_d), v_tz) end,
      'partner', case when v_status in ('cumplida', 'pendiente') then app.fmt_instant(app.fulfilled_at(v_partner, v_d), v_tz) end);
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
    v_message := case v_run ->> 'night' when 'salvada' then 'Anoche faltó un plan y se usó una vida. '
                                        when 'perdida' then 'Se acabaron las vidas: la racha volvió a 0. ' else '' end
      || format('Racha: %s. %s %s', app.fmt_days(v_n),
      case when v_me is not null then 'Tú ya cumpliste mañana.'
           else 'Te falta confirmar mañana; tienes hasta las 11:59 pm.' end,
      case when v_other is not null then v_name || ' ya confirmó.' else v_name || ' todavía no.' end)
      || case when v_n > 0 then ' ' || app.fmt_lives((v_run ->> 'lives')::int) else '' end;
  end if;

  return (v_run - 'days') || jsonb_build_object(
    'has_partner', v_partner is not null,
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

revoke all on all functions in schema app from public, anon, authenticated, service_role;
