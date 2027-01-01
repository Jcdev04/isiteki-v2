-- "Cumpliste lo que te propusiste" (spec 20). The same task as before, and it says whether it was
-- chosen for its day: also once it is done, when it no longer has a position.
create or replace function app.task_json(t public.tasks)
returns jsonb language sql stable set search_path = pg_catalog, public as $$
  select jsonb_build_object(
    'id', t.id,
    'title', t.title,
    'area_id', t.area_id,
    'area', (select a.name from public.areas a where a.id = t.area_id),
    'place', t.place,
    'day', t.day,
    'start_time', left(t.start_time::text, 5),
    'duration_min', t.duration_min,
    'priority', t.priority,
    'position', t.position,
    'chosen', t.position is not null or (t.completed_at is not null and t.last_position is not null),
    'rings', coalesce(t.rings, false),
    'done', t.completed_at is not null,
    'deleted', t.deleted_at is not null)
$$;

-- The same as before, and of the plan of today: how many it had, and whether the day already began.
create or replace function app.op_summary(p_actor uuid, p_args jsonb)
returns jsonb language plpgsql stable set search_path = pg_catalog, public, app as $$
declare
  v_today date := app.local_now(p_actor)::date;
  -- What is finished just after midnight is still of the night before: the day begins at four.
  v_dawn timestamptz := (v_today + time '04:00') at time zone (select timezone from public.profiles where id = p_actor);
begin
  return jsonb_build_object(
    'plan_min', app.plan_min(),
    'next_days', (select jsonb_agg(jsonb_build_object('day', d::date, 'name', app.fmt_day(d::date)) order by d)
                    from generate_series(v_today, v_today + 6, interval '1 day') d),
    'focus', (select app.task_json(t) from public.tasks t
               where t.user_id = p_actor and t.place = 'day' and t.day = v_today
                 and t.completed_at is null and t.deleted_at is null
               order by t.priority, t.start_time nulls last, t.created_at, t.id limit 1),
    'overdue_count', (select count(*) from public.tasks t where t.user_id = p_actor and t.place = 'day' and t.day < v_today
                        and t.completed_at is null and t.deleted_at is null),
    'today_plan', jsonb_build_object('status', app.day_status(p_actor, v_today),
                                'confirmation', app.confirmation(p_actor, v_today),
                                'chosen', app.chosen(p_actor, v_today),
                                -- Of the plan, also the ones that were moved to another day, or deleted, today.
                                'picked', (select count(*) from public.day_picks k where k.user_id = p_actor and k.day = v_today),
                                'began', exists (select 1 from public.tasks t where t.user_id = p_actor and t.completed_at >= v_dawn)
                                      or exists (select 1 from public.focus_sessions f where f.user_id = p_actor
                                                  and (f.started_at >= v_dawn or (f.ended_at is null and f.ends_at > app.now_of(p_actor)))),
                                'noted_count', (select count(*) from public.tasks t
                                                 where t.user_id = p_actor and t.day = v_today and t.position is null
                                                   and t.completed_at is null and t.deleted_at is null)),
    'tomorrow_plan', jsonb_build_object('status', app.day_status(p_actor, v_today + 1),
                                   'confirmation', app.confirmation(p_actor, v_today + 1),
                                   'chosen', app.chosen(p_actor, v_today + 1),
                                   'noted_count', (select count(*) from public.tasks t
                                                    where t.user_id = p_actor and t.day = v_today + 1 and t.position is null
                                                      and t.completed_at is null and t.deleted_at is null)),
    'inbox_count', (select count(*) from public.tasks t where t.user_id = p_actor and t.place in ('inbox', 'later')
                      and t.completed_at is null and t.deleted_at is null),
    'later_count', (select count(*) from public.tasks t where t.user_id = p_actor and t.place = 'later'
                      and t.completed_at is null and t.deleted_at is null));
end $$;

revoke all on all functions in schema app from public, anon, authenticated, service_role;
