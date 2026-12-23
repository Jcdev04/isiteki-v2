-- From Codex reviews 13 and 14. Three functions as they were, plus:
--   app.op_plan_day, app.op_organize  every change that moves or turns off an
--                    alarm says so (planning, choosing, replacing, "rings": false)
--   app.op_capture   a capture from before 22 Dec, sent again, is not duplicated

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
  v_since timestamptz := clock_timestamp();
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
  if v_day = v_today + 1 and cardinality(v_ids) < 2 then
    perform app.reject('INVALID_PLAN', 'Para mañana hacen falta 2 tareas, o decir que mañana descansas.');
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

  perform app.assert_no_overlap(p_actor, v_since);

  insert into public.day_plans (user_id, day, confirmed_at, rest)
  values (p_actor, v_day, v_now at time zone (select timezone from public.profiles where id = p_actor), false)
  on conflict (user_id, day) do nothing;
  v_inserted := found;

  return jsonb_build_object(
    'code', 'DAY_PLANNED',
    'message', format('Plan del %s confirmado: %s.', app.fmt_day(v_day), array_to_string(v_names, ', ')),
    'ids', to_jsonb(v_ids),
    'warnings', v_warnings || app.soon_warnings(p_actor, v_ids));
end $$;

create or replace function app.op_organize(p_actor uuid, p_args jsonb)
returns jsonb language plpgsql volatile set search_path = pg_catalog, public, app as $$
declare
  v_changes jsonb := p_args -> 'changes';
  ch jsonb;
  v_action text;
  t public.tasks;
  n public.tasks;
  o public.tasks;
  v_place text;
  v_day date;
  v_start time;
  v_duration int;
  v_pos int;
  v_ids uuid[] := '{}';
  v_warnings jsonb := '[]';
  v_warn text;
  v_since timestamptz := clock_timestamp();
  v_messages text[] := '{}';
  v_id uuid;
  v_recovered uuid[] := '{}';
  v_extra text;
begin
  if v_changes is null or jsonb_typeof(v_changes) <> 'array' or jsonb_array_length(v_changes) = 0 then
    perform app.reject('INVALID_INPUT', 'Falta la lista de cambios (changes).');
  end if;
  if jsonb_array_length(v_changes) > 50 then
    perform app.reject('INVALID_INPUT', 'Son más de 50 cambios. Hazlos en dos partes.');
  end if;

  for ch in select * from jsonb_array_elements(v_changes) loop
    v_action := ch ->> 'action';
    t := app.own_task(p_actor, ch ->> 'id', v_action = 'recuperar');
    v_ids := v_ids || t.id;

    -- A field that does not go with the action is refused: whoever sent it
    -- must know that it changed nothing. A null asks for nothing.
    select string_agg(e.key, ', ' order by e.key) into v_extra
      from jsonb_each(ch) e
     where jsonb_typeof(e.value) <> 'null' and e.key not in ('action', 'id')
       and e.key <> all (case v_action
             when 'editar' then array['title', 'area_id', 'duration_min', 'rings']
             when 'mover' then array['place', 'day', 'start_time', 'duration_min']
             when 'elegir' then array['day', 'position']
             when 'reemplazar' then array['new_id']
             else '{}'::text[] end);
    if v_extra is not null and v_action in ('editar', 'mover', 'elegir', 'sacar', 'reemplazar', 'eliminar', 'recuperar') then
      perform app.reject('INVALID_INPUT', format('La acción "%s" no lleva: %s.%s', v_action, v_extra,
        case when v_action = 'editar' then ' El día, el lugar y la hora se cambian con "mover".' else '' end));
    end if;

    if v_action in ('mover', 'elegir', 'reemplazar') and t.completed_at is not null then
      perform app.reject('INVALID_INPUT',
        format('"%s" ya está hecha. Para moverla o elegirla, primero deshazla con completar_tarea.', t.title));
    end if;

    case v_action

    when 'editar' then
      if ch ? 'title' then
        if char_length(btrim(coalesce(ch ->> 'title', ''))) not between 1 and 200 then
          perform app.reject('INVALID_INPUT', 'El título va de 1 a 200 caracteres.');
        end if;
        t.title := btrim(ch ->> 'title');
      end if;
      if ch ? 'area_id' then
        t.area_id := app.own_area(p_actor, ch -> 'area_id');
      end if;
      if ch ? 'duration_min' or ch ? 'rings' then
        if t.start_time is null then
          perform app.reject('INVALID_INPUT',
            format('"%s" no tiene hora. La duración y la alarma van solo con hora; ponle hora con la acción "mover".', t.title));
        end if;
      end if;
      if ch ? 'duration_min' then
        v_duration := (ch ->> 'duration_min')::int;
        perform app.check_duration(t.start_time, v_duration);
        t.duration_min := v_duration;
      end if;
      if ch ? 'rings' then
        if not coalesce((ch ->> 'rings')::boolean, false) then
          v_warn := app.alarm_warning(t);   -- it was on: the phone may still have it
          if v_warn is not null then v_warnings := v_warnings || to_jsonb(v_warn); end if;
        end if;
        t.rings := coalesce((ch ->> 'rings')::boolean, false);
      end if;
      update public.tasks set title = t.title, area_id = t.area_id, duration_min = t.duration_min, rings = t.rings
       where id = t.id;

    when 'mover' then
      v_place := coalesce(ch ->> 'place', case when ch ? 'day' then 'day' else t.place end);
      if v_place not in ('inbox', 'day', 'later') then
        perform app.reject('INVALID_INPUT', 'El lugar es "inbox", "day" o "later".');
      end if;
      if v_place in ('inbox', 'later') then
        if app.parse_time(ch -> 'start_time') is not null then
          perform app.reject('INVALID_INPUT', format('"%s" tiene hora pero no día. Una hora necesita un día.', t.title));
        end if;
        if ch ->> 'day' is not null or ch ->> 'duration_min' is not null then
          perform app.reject('INVALID_INPUT', format('En el Inbox y en Para después no hay día ni duración. Para poner "%s" en un día, usa place "day".', t.title));
        end if;
        v_warn := case when t.start_time is not null then app.alarm_warning(t) end;
        update public.tasks set place = v_place, day = null, position = null,
               start_time = null, duration_min = null, rings = null
         where id = t.id;
        if t.position is not null then perform app.renumber(p_actor, t.day); end if;
      else
        v_day := coalesce(app.parse_date(ch -> 'day', 'day'), t.day);
        if v_day is null then
          perform app.reject('INVALID_INPUT', format('Falta el día para "%s".', t.title));
        end if;
        if ch ? 'start_time' then
          v_start := app.parse_time(ch -> 'start_time');
        else
          v_start := t.start_time;
        end if;
        if v_start is null then
          if ch ->> 'duration_min' is not null then
            perform app.reject('INVALID_INPUT', format('"%s" tiene duración pero no hora. La duración va solo con hora.', t.title));
          end if;
          v_duration := null;
        elsif ch ? 'duration_min' then
          v_duration := (ch ->> 'duration_min')::int;
        else
          v_duration := coalesce(t.duration_min, 60);
        end if;
        if v_start is not null then
          perform app.check_duration(v_start, v_duration);
        end if;
        v_warn := case when t.start_time is distinct from v_start or t.day is distinct from v_day
                       then app.alarm_warning(t) end;
        update public.tasks set
               place = 'day', day = v_day,
               position = case when t.day = v_day then t.position end,
               start_time = v_start, duration_min = v_duration,
               -- An hour put for the first time rings. A task that had one keeps its choice.
               rings = case when v_start is null then null when t.start_time is null then true else coalesce(t.rings, false) end
         where id = t.id;
        if t.position is not null and t.day <> v_day then perform app.renumber(p_actor, t.day); end if;
      end if;
      if v_warn is not null then v_warnings := v_warnings || to_jsonb(v_warn); end if;

    when 'elegir' then
      v_day := coalesce(app.parse_date(ch -> 'day', 'day'), t.day);
      if v_day is null then
        perform app.reject('INVALID_INPUT', format('Falta el día para elegir "%s".', t.title));
      end if;
      if not exists (select 1 from public.day_plans dp where dp.user_id = p_actor and dp.day = v_day) then
        perform app.reject('INVALID_PLAN',
          format('El %s todavía no tiene plan confirmado. La primera vez se confirma con planificar_dia.', app.fmt_day(v_day)));
      end if;
      if t.day is distinct from v_day then
        v_warn := app.alarm_warning(t);
        if v_warn is not null then v_warnings := v_warnings || to_jsonb(v_warn); end if;
        update public.tasks set place = 'day', day = v_day, position = null where id = t.id;
        if t.position is not null then perform app.renumber(p_actor, t.day); end if;
      elsif t.position is not null then
        update public.tasks set position = null where id = t.id;
      end if;
      v_pos := app.insert_at(p_actor, t.id, v_day,
                             coalesce((ch ->> 'position')::int, case when t.day = v_day then t.position end, 3));
      if v_pos is null then
        perform app.reject('PLAN_FULL',
          format('El plan del %s ya tiene 3 elegidas. Para meter esta, reemplaza una (acción "reemplazar") o saca una primero (acción "sacar").', app.fmt_day(v_day)),
          jsonb_build_object('options', jsonb_build_array('replace', 'remove', 'cancel')));
      end if;

    when 'sacar' then
      if t.position is not null then
        update public.tasks set position = null where id = t.id;
        perform app.renumber(p_actor, t.day);
      end if;

    when 'reemplazar' then
      if t.position is null then
        perform app.reject('INVALID_PLAN', format('"%s" no es una elegida; no hay nada que reemplazar.', t.title));
      end if;
      n := app.own_task(p_actor, ch ->> 'new_id');
      if n.completed_at is not null then
        perform app.reject('INVALID_PLAN', format('"%s" ya está hecha.', n.title));
      end if;
      v_ids := v_ids || n.id;
      if n.position is not null and n.day = t.day then
        perform app.reject('INVALID_PLAN', format(
          '"%s" ya es una elegida de ese día. Para cambiar el orden usa la acción "elegir" con position.', n.title));
      end if;
      update public.tasks set position = null where id = t.id;
      if n.day is distinct from t.day then
        v_warn := app.alarm_warning(n);
        if v_warn is not null then v_warnings := v_warnings || to_jsonb(v_warn); end if;
      end if;
      update public.tasks set place = 'day', day = t.day, position = t.position where id = n.id;
      if n.position is not null and n.day <> t.day then perform app.renumber(p_actor, n.day); end if;
      perform app.renumber(p_actor, t.day);

    when 'eliminar' then
      update public.tasks set deleted_at = clock_timestamp(), last_position = coalesce(position, last_position), position = null
       where id = t.id;
      if t.position is not null then perform app.renumber(p_actor, t.day); end if;
      if t.completed_at is null and t.start_time is not null then
        v_warn := app.alarm_warning(t);
        if v_warn is not null then v_warnings := v_warnings || to_jsonb(v_warn); end if;
      end if;

    when 'recuperar' then
      if t.deleted_at is not null then
        update public.tasks set deleted_at = null where id = t.id;
        if t.place = 'day' and t.completed_at is null then
          if t.start_time is not null then
            v_recovered := v_recovered || t.id;   -- its time is checked when the batch ends
          end if;
          if t.last_position is not null
             and exists (select 1 from public.day_plans dp where dp.user_id = p_actor and dp.day = t.day) then
            v_pos := app.insert_at(p_actor, t.id, t.day, t.last_position);
            if v_pos is null then
              v_warnings := v_warnings || to_jsonb(format(
                'El plan ya tiene 3 elegidas, así que "%s" volvió como anotada.', t.title));
            end if;
          end if;
        end if;
        update public.tasks set last_position = null where id = t.id and completed_at is null;
      end if;

    else
      perform app.reject('INVALID_INPUT',
        'Cada cambio lleva "action": editar, mover, elegir, sacar, reemplazar, eliminar o recuperar.');
    end case;
  end loop;

  -- A recovered task keeps its time only if, after the whole batch, the
  -- stretch is free. If not, it comes back without time and says so.
  foreach v_id in array v_recovered loop
    o := app.find_overlap(p_actor, v_id);
    if o.id is not null then
      update public.tasks set start_time = null, duration_min = null, rings = null where id = v_id
      returning * into t;
      v_warnings := v_warnings || to_jsonb(format(
        'Su hora ya la ocupa "%s", así que "%s" volvió sin hora.', o.title, t.title));
    end if;
  end loop;

  perform app.assert_no_overlap(p_actor, v_since);

  -- One sentence per task the call named, in the order given.
  select array_agg(app.describe(tk) order by x.k) into v_messages
    from (select u, min(k) as k from unnest(v_ids) with ordinality as y(u, k) group by u) x
    join public.tasks tk on tk.id = x.u;

  return jsonb_build_object(
    'code', 'TASKS_UPDATED',
    'message', case when cardinality(v_messages) <= 5 then array_to_string(v_messages, ' ')
                    else format('Guardé %s cambios.', cardinality(v_messages)) end,
    'ids', to_jsonb(v_ids),
    'warnings', v_warnings || app.soon_warnings(p_actor, v_ids));
end $$;

create or replace function app.op_capture(p_actor uuid, p_args jsonb)
returns jsonb language plpgsql volatile set search_path = pg_catalog, public, app as $$
declare
  v_items jsonb := p_args -> 'items';
  v_item jsonb;
  v_i int;
  v_client text;
  v_title text;
  v_day date;
  v_start time;
  v_duration int;
  v_id uuid;
  v_ids uuid[] := '{}';
  v_inbox int := 0;
  v_extra text;
  v_days int := 0;
  v_ring int := 0;
  v_rings boolean;
  v_since timestamptz := clock_timestamp();
begin
  if v_items is null or jsonb_typeof(v_items) <> 'array' or jsonb_array_length(v_items) = 0 then
    perform app.reject('INVALID_INPUT', 'Falta la lista de tareas (items).');
  end if;
  if jsonb_array_length(v_items) > 30 then
    perform app.reject('INVALID_INPUT', 'Son más de 30 tareas. Guárdalas en dos partes.');
  end if;

  for v_item, v_i in select e, n from jsonb_array_elements(v_items) with ordinality as x(e, n) loop
    -- The content is part of the name: the same request_id used again after
    -- its answer was cleaned (7 days) finds only the very same task.
    v_client := coalesce(nullif(v_item ->> 'client_id', ''),
                         (p_args ->> 'request_id') || '#' || v_i || '#' || md5(v_item::text));

    -- Until 22 Dec the name had no content: one of those, sent again by a phone
    -- that never got its answer, is the same task if it has the same title.
    select t.id into v_id from public.tasks t
     where t.user_id = p_actor
       and (t.client_id = v_client
            or (nullif(v_item ->> 'client_id', '') is null
                and t.client_id = (p_args ->> 'request_id') || '#' || v_i
                and t.title = btrim(v_item ->> 'title')))
     limit 1;
    if found then
      v_ids := v_ids || v_id;
      continue;
    end if;

    v_title := btrim(coalesce(v_item ->> 'title', ''));
    if char_length(v_title) not between 1 and 200 then
      perform app.reject('INVALID_INPUT', format('La tarea %s necesita un título de 1 a 200 caracteres.', v_i));
    end if;
    -- A field that does not exist is refused, never dropped in silence: whoever
    -- sent "fecha" instead of "day" must know the day was not kept.
    select string_agg(e.key, ', ' order by e.key) into v_extra
      from jsonb_each(v_item) e
     where jsonb_typeof(e.value) <> 'null'
       and e.key <> all (array['title', 'area_id', 'day', 'start_time', 'duration_min', 'rings', 'client_id']);
    if v_extra is not null then
      perform app.reject('INVALID_INPUT', format('Una tarea nueva no lleva: %s.', v_extra));
    end if;
    v_day := app.parse_date(v_item -> 'day', 'day');
    v_start := app.parse_time(v_item -> 'start_time');
    if v_start is not null and v_day is null then
      perform app.reject('INVALID_INPUT', format('"%s" tiene hora pero no día. Una hora necesita un día.', v_title));
    end if;
    v_duration := null;
    if v_start is null and v_item ->> 'duration_min' is not null then
      perform app.reject('INVALID_INPUT', format('"%s" tiene duración pero no hora. La duración va solo con hora.', v_title));
    end if;
    if v_start is null and coalesce((v_item ->> 'rings')::boolean, false) then
      perform app.reject('INVALID_INPUT', format('"%s" no tiene hora. La alarma va solo con hora.', v_title));
    end if;
    -- With its hour, it rings, unless asked not to.
    v_rings := case when v_start is not null then coalesce((v_item ->> 'rings')::boolean, true) end;
    if v_start is not null then
      v_duration := coalesce((v_item ->> 'duration_min')::int, 60);
      perform app.check_duration(v_start, v_duration);
    end if;

    insert into public.tasks (user_id, title, area_id, place, day, start_time, duration_min, rings, client_id)
    values (p_actor, v_title, app.own_area(p_actor, v_item -> 'area_id'),
            case when v_day is null then 'inbox' else 'day' end, v_day,
            v_start, v_duration, v_rings, v_client)
    returning id into v_id;
    v_ids := v_ids || v_id;
    if v_rings and v_day + v_start > app.local_now(p_actor) then v_ring := v_ring + 1; end if;
    if v_day is null then v_inbox := v_inbox + 1; else v_days := v_days + 1; end if;
  end loop;

  perform app.assert_no_overlap(p_actor, v_since);

  return jsonb_build_object(
    'code', 'TASKS_CAPTURED',
    'message', case
      when v_inbox + v_days = 0 then 'Esas tareas ya estaban guardadas; no se duplicó nada.'
      when v_days = 0 then format('Guardé %s en tu Inbox.', case v_inbox when 1 then '1 tarea' else v_inbox || ' tareas' end)
      when v_inbox = 0 then format('Guardé %s con su día.', case v_days when 1 then '1 tarea' else v_days || ' tareas' end)
      else format('Guardé %s en tu Inbox y %s con su día.', v_inbox, v_days) end
      || case v_ring when 0 then '' when 1 then ' Una sonará a su hora.' else format(' %s sonarán a su hora.', v_ring) end,
    'ids', to_jsonb(v_ids),
    'warnings', app.soon_warnings(p_actor, v_ids));
end $$;

revoke all on all functions in schema app from public, anon, authenticated, service_role;
