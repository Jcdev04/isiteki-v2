-- Found in the review of 23 Dec. No data changes; two functions as they were, plus:
--   app.op_complete  undoing says that the alarm will ring again, and its
--                    message is right also when the title has the word "quedó"
--   app.op_organize  recovering says that the alarm will ring again; no
--                    message names a tool: the app shows them to the person

-- What came back with its alarm on, and when it will ring. Null: it will not.
create or replace function app.rings_again(p_actor uuid, t public.tasks)
returns text language sql stable set search_path = pg_catalog, app as $$
  select case when coalesce(t.rings, false) and t.start_time is not null
               and t.completed_at is null and t.deleted_at is null
               and t.day + t.start_time > app.local_now(p_actor)
    then format('"%s" volverá a sonar el %s a las %s.', t.title, app.fmt_day(t.day), app.fmt_min(app.minutes(t.start_time))) end
$$;

create or replace function app.op_complete(p_actor uuid, p_args jsonb)
returns jsonb language plpgsql volatile set search_path = pg_catalog, public, app as $$
declare
  t public.tasks;
  o public.tasks;
  v_done boolean := coalesce((p_args ->> 'done')::boolean, true);
  v_pos int;
  v_warnings jsonb := '[]';
  v_warn text;
begin
  t := app.own_task(p_actor, p_args ->> 'id');

  if v_done then
    if t.completed_at is null then
      update public.tasks set completed_at = clock_timestamp(), last_position = position, position = null
       where id = t.id;
      if t.position is not null then perform app.renumber(p_actor, t.day); end if;
      v_warn := case when t.start_time is not null then app.alarm_warning(t) end;
      if v_warn is not null then v_warnings := v_warnings || to_jsonb(v_warn); end if;
    end if;
  elsif t.completed_at is not null then
    update public.tasks set completed_at = null where id = t.id;
    if t.start_time is not null then
      o := app.find_overlap(p_actor, t.id);
      if o.id is not null then
        update public.tasks set start_time = null, duration_min = null, rings = null where id = t.id;
        v_warnings := v_warnings || to_jsonb(format(
          'Su hora ya la ocupa "%s", así que "%s" volvió sin hora.', o.title, t.title));
      end if;
    end if;
    if t.last_position is not null and t.place = 'day' then
      v_pos := app.insert_at(p_actor, t.id, t.day, t.last_position);
      if v_pos is null then
        v_warnings := v_warnings || to_jsonb(format(
          'El plan ya tiene 3 elegidas, así que "%s" volvió como anotada.', t.title));
      end if;
    end if;
    update public.tasks set last_position = null where id = t.id returning * into t;
    v_warn := app.rings_again(p_actor, t);
    if v_warn is not null then v_warnings := v_warnings || to_jsonb(v_warn); end if;
    v_warnings := v_warnings || app.soon_warnings(p_actor, array[t.id]);
  end if;

  select * into t from public.tasks where id = t.id;
  return jsonb_build_object(
    'code', case when v_done then 'TASK_COMPLETED' else 'TASK_REOPENED' end,
    'message', case when v_done then format('"%s" quedó hecha.', t.title)
                    else format('"%s" volvió a pendientes', t.title)
                         -- What follows the title: a title may have the word "quedó" too.
                         || substr(app.describe(t), char_length(format('"%s" quedó', t.title)) + 1) end,
    'ids', jsonb_build_array(t.id),
    'warnings', v_warnings);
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
        format('"%s" ya está hecha. Para moverla o elegirla, primero devuélvela a pendientes.', t.title));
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
            format('"%s" no tiene hora. La duración y la alarma van solo con hora; ponle hora primero.', t.title));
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
          format('El %s todavía no tiene plan confirmado. Primero planifica ese día y confírmalo.', app.fmt_day(v_day)));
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
          format('El plan del %s ya tiene 3 elegidas. Para meter esta, reemplaza una o saca una primero.', app.fmt_day(v_day)),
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
          '"%s" ya es una elegida de ese día. Para cambiar el orden, elígela en otra posición.', n.title));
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
    else
      select * into t from public.tasks where id = v_id;
      v_warn := app.rings_again(p_actor, t);
      if v_warn is not null then v_warnings := v_warnings || to_jsonb(v_warn); end if;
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

revoke all on all functions in schema app from public, anon, authenticated, service_role;
