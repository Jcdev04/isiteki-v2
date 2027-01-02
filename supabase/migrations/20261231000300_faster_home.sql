-- Spec 11, part 3: the same answers, sooner. With a year of use `home` went
-- from 50-72 ms to about 11 (measured in memory, pruebas/carga/).

-- One look at the plans instead of one per day.
create or replace function app.streak_count(p_actor uuid) returns int language plpgsql stable set search_path = pg_catalog, public, app as $$
declare v_users uuid[]; v_first date; v_d date := app.local_now(p_actor)::date + 1;
begin
  select users, first_day into v_users, v_first from app.streak_scope(p_actor);
  if not app.all_fulfilled(v_users, v_d) then v_d := v_d - 1; end if;
  return (select count(*) from (
    select dp.day, row_number() over (order by dp.day desc) as n
      from public.day_plans dp join public.profiles p on p.id = dp.user_id
     where dp.user_id = any(v_users) and dp.day between v_first and v_d and dp.confirmed_at < (dp.day::timestamp at time zone p.timezone)
     group by dp.day having count(*) = cardinality(v_users)) x where x.day = v_d + 1 - x.n::int);
end $$;

-- The sessions of those days, by the index that already exists.
create or replace function app.focus_seconds(p_actor uuid, p_from date, p_to date) returns int language sql stable set search_path = pg_catalog, public, app as $$
  select coalesce(sum(app.focus_worked(f, (select app.now_of(p_actor)))), 0)::int from public.focus_sessions f, public.profiles p
   where p.id = p_actor and f.user_id = p_actor and f.started_at >= p_from::timestamp at time zone p.timezone and f.started_at < (p_to + 1)::timestamp at time zone p.timezone $$;

-- The clock is read once, not once per task.
create or replace function app.op_alarms(p_actor uuid)
returns jsonb language sql stable set search_path = pg_catalog, public, app as $$
  select jsonb_build_object('items', coalesce(jsonb_agg(app.task_json(t) order by t.day, t.start_time), '[]'))
    from public.tasks t
   where t.user_id = p_actor and t.rings and t.start_time is not null
     and t.completed_at is null and t.deleted_at is null
     and t.day >= (select app.local_now(p_actor)::date)
$$;

create or replace function app.op_home(p_actor uuid)
returns jsonb language sql stable set search_path = pg_catalog, public, app as $$
  select jsonb_build_object(
    'summary', app.op_summary(p_actor, '{}') || jsonb_build_object('streak', app.op_streak(p_actor, '{}')),
    -- Every pending task, wherever it is, and what was already done of today.
    'tasks', (select coalesce(jsonb_agg(app.task_json(t) order by t.created_at, t.id), '[]')
                from public.tasks t
               where t.user_id = p_actor and t.deleted_at is null
                 and (t.completed_at is null or (t.place = 'day' and t.day = (select app.local_now(p_actor)::date)))),
    'areas', app.op_areas(p_actor, '{}') -> 'areas',
    'profile', (app.op_profile(p_actor, '{}') -> 'profile') - 'context',
    'alarms', app.op_alarms(p_actor) -> 'items',
    'focus', jsonb_build_object('current', app.focus_current(p_actor),
                                'today_sec', app.focus_seconds(p_actor, app.local_now(p_actor)::date, app.local_now(p_actor)::date),
                                'by_task', app.focus_by_task(p_actor)),
    'week', app.op_week(p_actor, '{}'))
$$;

revoke all on all functions in schema app from public, anon, authenticated, service_role;
