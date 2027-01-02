-- Two things Jesús asked for on December 30, 2026.
--
-- 1. A plan for tomorrow needs three tasks, not two. The number is in one
--    place and travels to the app, so the app never asks for another one.
--    What was already confirmed with two stays confirmed: no streak is lost.
-- 2. How long was worked on each task, adding all its sessions.
create or replace function app.plan_min()
returns int language sql immutable set search_path = pg_catalog as $$ select 3 $$;

-- The same as before, with that number.
create or replace function app.op_plan_day(p_actor uuid, p_args jsonb)
returns jsonb language plpgsql volatile set search_path = pg_catalog, public, app as $$
declare
  v_now timestamp := app.local_now(p_actor);   -- after the lock: real time
  v_today date := v_now::date;
  v_day date := app.parse_date(p_args -> 'day', 'day');
  v_rest boolean := coalesce((p_args ->> 'rest')::boolean, false);
  v_ids uuid[];
  v_raw text;
  v_id uuid;
  v_i int := 0;
  t public.tasks;
  v_old_days date[] := '{}';
  v_d date;
  v_inserted boolean;
  v_names text[] := '{}';
  v_warn text;
  v_warnings jsonb := '[]';
begin
  if v_day is null then
    perform app.reject('INVALID_INPUT', 'Falta el día (day) como fecha concreta, por ejemplo 2026-12-24.');
  end if;
  if app.parse_date(p_args -> 'expected_today', 'expected_today') is null then
    perform app.reject('INVALID_INPUT', 'Falta expected_today: el today que trajo la respuesta con la que se armó la propuesta.');
  end if;
  -- The caller says which 'today' the person saw when choosing. If midnight
  -- passed since then, a plan for 'tomorrow' must not turn into one for today.
  if v_day < v_today or app.parse_date(p_args -> 'expected_today', 'expected_today') is distinct from v_today then
    perform app.reject('DATE_CHANGED',
      format('La fecha cambió: ahora hoy es %s (%s). No se confirmó nada; pregunta de nuevo con la fecha correcta.',
             app.fmt_day(v_today), v_today),
      jsonb_build_object('options', jsonb_build_array('plan_today', 'plan_tomorrow', 'cancel')));
  end if;
  if v_day > v_today + 1 then
    perform app.reject('INVALID_PLAN', 'Solo se planifica hoy o mañana. Para otro día, anota la tarea con organizar_tareas.');
  end if;

  if v_rest then
    if v_day <> v_today + 1 then
      perform app.reject('INVALID_PLAN', 'El descanso solo vale para mañana.');
    end if;
    if jsonb_array_length(coalesce(p_args -> 'task_ids', '[]')) > 0 then
      perform app.reject('INVALID_PLAN', 'Un descanso va sin tareas. Elige tareas o descanso, no las dos cosas.');
    end if;
    insert into public.day_plans (user_id, day, confirmed_at, rest)
    values (p_actor, v_day, v_now at time zone (select timezone from public.profiles where id = p_actor), true)
    on conflict (user_id, day) do nothing;
    v_inserted := found;
    return jsonb_build_object(
      'code', 'REST_CONFIRMED',
      'message', case when v_inserted
        then format('Mañana, %s, queda como descanso. Las tareas anotadas no se movieron.', app.fmt_day(v_day))
        else format('El %s ya estaba confirmado; se mantiene la primera confirmación.', app.fmt_day(v_day)) end,
      'ids', '[]'::jsonb,
      'warnings', '[]'::jsonb);
  end if;

  if jsonb_typeof(coalesce(p_args -> 'task_ids', 'null')) <> 'array' then
    perform app.reject('INVALID_PLAN', 'Elige al menos una tarea (task_ids). Un día vacío no es descanso.');
  end if;
  v_ids := '{}';
  for v_raw in select jsonb_array_elements_text(p_args -> 'task_ids') loop
    t := app.own_task(p_actor, v_raw);
    if t.id = any(v_ids) then
      perform app.reject('INVALID_PLAN', format('"%s" está repetida.', t.title));
    end if;
    if t.completed_at is not null then
      perform app.reject('INVALID_PLAN', format('"%s" ya está hecha. Elige tareas pendientes.', t.title));
    end if;
    v_ids := v_ids || t.id;
  end loop;
  if cardinality(v_ids) = 0 then
    perform app.reject('INVALID_PLAN', 'Elige al menos una tarea. Un día vacío no es descanso.');
  end if;
  if cardinality(v_ids) > 3 then
    perform app.reject('PLAN_FULL', 'Son más de 3. El plan lleva como máximo 3 elegidas: elige 3 o menos.');
  end if;
  if v_day = v_today + 1 and cardinality(v_ids) < app.plan_min() then
    perform app.reject('INVALID_PLAN', format('Para mañana hacen falta %s tareas, o decir que mañana descansas.', app.plan_min()));
  end if;

  -- Chosen tasks that did not come stay noted on the day, without position.
  update public.tasks set position = null
   where user_id = p_actor and day = v_day and position is not null and not (id = any(v_ids));

  foreach v_id in array v_ids loop
    select * into t from public.tasks where id = v_id;
    if t.position is not null and t.day <> v_day then
      v_old_days := v_old_days || t.day;
    end if;
    if t.day is distinct from v_day then
      v_warn := app.alarm_warning(t);
      if v_warn is not null then v_warnings := v_warnings || to_jsonb(v_warn); end if;
    end if;
    update public.tasks set position = null where id = v_id;
  end loop;
  foreach v_id in array v_ids loop
    v_i := v_i + 1;
    update public.tasks set place = 'day', day = v_day, position = v_i where id = v_id
    returning * into t;
    v_names := v_names || format('%s. "%s"', v_i, t.title);
  end loop;
  foreach v_d in array v_old_days loop
    perform app.renumber(p_actor, v_d);
  end loop;


  insert into public.day_plans (user_id, day, confirmed_at, rest)
  values (p_actor, v_day, v_now at time zone (select timezone from public.profiles where id = p_actor), false)
  on conflict (user_id, day) do nothing;
  v_inserted := found;

  return jsonb_build_object(
    'code', 'DAY_PLANNED',
    'message', format('Plan del %s confirmado: %s.', app.fmt_day(v_day), array_to_string(v_names, ', ')),
    'ids', to_jsonb(v_ids),
    'warnings', v_warnings || app.overlap_warnings(p_actor, v_ids) || app.soon_warnings(p_actor, v_ids));
end $$;

-- The same as before, and it says the number.
create or replace function app.op_summary(p_actor uuid, p_args jsonb)
returns jsonb language plpgsql stable set search_path = pg_catalog, public, app as $$
declare
  v_today date := app.local_now(p_actor)::date;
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

-- Seconds worked on each pending task, in the sessions already ended. The one
-- running is not here: the device that shows it counts it itself.
create or replace function app.focus_by_task(p_actor uuid)
returns jsonb language sql stable set search_path = pg_catalog, public, app as $$
  select coalesce(jsonb_object_agg(x.task_id, x.sec), '{}')
    from (select f.task_id, sum(f.worked_sec)::int as sec
            from public.focus_sessions f join public.tasks t on t.id = f.task_id
           where f.user_id = p_actor and f.ended_at is not null
             and t.user_id = p_actor and t.completed_at is null and t.deleted_at is null
           group by f.task_id having sum(f.worked_sec) > 0) x
$$;

-- The same as before, with the time of each task.
create or replace function app.op_home(p_actor uuid)
returns jsonb language sql stable set search_path = pg_catalog, public, app as $$
  select jsonb_build_object(
    'summary', app.op_summary(p_actor, '{}') || jsonb_build_object('streak', app.op_streak(p_actor, '{}')),
    -- Every pending task, wherever it is, and what was already done of today.
    'tasks', (select coalesce(jsonb_agg(app.task_json(t) order by t.created_at, t.id), '[]')
                from public.tasks t
               where t.user_id = p_actor and t.deleted_at is null
                 and (t.completed_at is null or (t.place = 'day' and t.day = app.local_now(p_actor)::date))),
    'areas', app.op_areas(p_actor, '{}') -> 'areas',
    'profile', app.op_profile(p_actor, '{}') -> 'profile',
    'alarms', app.op_alarms(p_actor) -> 'items',
    'focus', jsonb_build_object('current', app.focus_current(p_actor),
                                'today_sec', app.focus_seconds(p_actor, app.local_now(p_actor)::date, app.local_now(p_actor)::date),
                                'by_task', app.focus_by_task(p_actor)),
    'week', app.op_week(p_actor, '{}'))
$$;

revoke all on all functions in schema app from public, anon, authenticated, service_role;
