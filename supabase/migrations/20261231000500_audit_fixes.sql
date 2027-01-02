-- What the audit of specs 16 and 17 found (December 31, 2026). Three functions, each with one change.

-- 1. Planning tomorrow with something chosen today erased it from the review of today.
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
    -- With its day at once: passed from today to tomorrow it was chosen and not done, not taken out (keep_pick).
    update public.tasks set place = 'day', day = v_day, position = null where id = v_id;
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

-- 2. Claude said a focus had started when the one of the phone went on.
create or replace function app.op_focus_now(p_actor uuid, p_args jsonb)
returns jsonb language plpgsql volatile set search_path = pg_catalog, public, app as $$
declare
  v_now timestamptz := app.now_of(p_actor);
  v_ms bigint := (extract(epoch from v_now) * 1000)::bigint;
  v_min int := coalesce((p_args ->> 'minutes')::int, 25);
  v_before jsonb := app.focus_brief(p_actor);
  v_said text;
  v_code text;
  t public.tasks;
begin
  if p_args ->> 'action' = 'empezar' then
    if v_min not between 5 and 180 then
      perform app.reject('INVALID_INPUT', 'Un enfoque va de 5 a 180 minutos.');
    end if;
    if p_args ->> 'task_id' is not null then
      t := app.own_task(p_actor, p_args ->> 'task_id');
      if t.completed_at is not null then
        perform app.reject('INVALID_INPUT', format('"%s" ya está hecha.', t.title));
      end if;
    end if;
    -- The one that was open is closed first, with its time: from a phone with its clock ahead, it would look newer and win.
    update public.focus_sessions f set worked_sec = app.focus_worked(f, v_now), ended_at = v_now, updated_at = v_now, revision = f.revision + 1
     where f.user_id = p_actor and f.ended_at is null;
    perform app.op_focus(p_actor, jsonb_build_object('id', gen_random_uuid(), 'task_id', t.id, 'started_at', v_ms, 'phase', 'work', 'round', 1,
      'phase_min', v_min, 'work_min', v_min, 'rest_min', 5, 'ends_at', v_ms + v_min * 60000::bigint, 'worked_sec', 0, 'revision', 0));
    v_code := 'FOCUS_STARTED';
    v_said := format('Enfoque de %s min%s.', v_min, coalesce(' en "' || t.title || '"', ''))
      || case when v_before is not null then format(' Se cerró el de "%s", con %s min.', v_before ->> 'title', v_before ->> 'worked_min') else '' end
      || ' Abre Isiteki para ver el reloj en el teléfono.';
  elsif p_args ->> 'action' = 'terminar' then
    if v_before is null then
      perform app.reject('NOT_FOUND', 'No hay ningún enfoque abierto.');
    end if;
    update public.focus_sessions f set worked_sec = app.focus_worked(f, v_now), ended_at = v_now, updated_at = v_now, revision = f.revision + 1
     where f.user_id = p_actor and f.ended_at is null;
    v_code := 'FOCUS_ENDED';
    v_said := format('Enfoque terminado: %s min en "%s".', v_before ->> 'worked_min', v_before ->> 'title');
  else
    perform app.reject('INVALID_INPUT', 'La acción es "empezar" o "terminar".');
  end if;
  return jsonb_build_object('ok', true, 'code', v_code, 'message', v_said, 'changed', '[]'::jsonb, 'warnings', '[]'::jsonb,
    'focus_session', app.focus_brief(p_actor));
end $$;

-- 3. The same achievement was celebrated again on the next day.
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
      || case when p_day > app.local_now(p_actor)::date and v_run #>> '{achievements,-1,day}' = p_day::text   -- once: not again when planning that same day
              then format(' ¡Logro nuevo: %s juntos!', app.fmt_days((v_run #>> '{achievements,-1,days}')::int)) else '' end;
  end if;
  if p_day <= app.local_now(p_actor)::date then
    return '';   -- that day is already resolved
  end if;
  return format(' Para la racha falta que confirme %s.', app.person_name(v_partner));
end $$;

revoke all on all functions in schema app from public, anon, authenticated, service_role;
