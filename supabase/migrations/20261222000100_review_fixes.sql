-- Review of 22 Dec 2026. These functions again, whole, because the earlier
-- migrations are already applied and are never edited:
--   app.op_capture   a reused request_id never hides new tasks; a duration
--                    without an hour is refused.
--   app.op_organize  a field that does not go with the action is refused, not
--                    dropped in silence (spec 01, "Campos").
--   app.op_list      text and id filter every list, "find" also by day; % and _
--                    are plain letters; the last deleted comes first.
--   app.run          a rejection is not remembered; a value of the wrong type
--                    answers INVALID_INPUT also when reading.
--   app.on_new_user  a very long account name does not stop the account.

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
  v_days int := 0;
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

    select t.id into v_id from public.tasks t where t.user_id = p_actor and t.client_id = v_client;
    if found then
      v_ids := v_ids || v_id;
      continue;
    end if;

    v_title := btrim(coalesce(v_item ->> 'title', ''));
    if char_length(v_title) not between 1 and 200 then
      perform app.reject('INVALID_INPUT', format('La tarea %s necesita un título de 1 a 200 caracteres.', v_i));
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
    if v_start is not null then
      v_duration := coalesce((v_item ->> 'duration_min')::int, 60);
      perform app.check_duration(v_start, v_duration);
    end if;

    insert into public.tasks (user_id, title, area_id, place, day, start_time, duration_min, rings, client_id)
    values (p_actor, v_title, app.own_area(p_actor, v_item -> 'area_id'),
            case when v_day is null then 'inbox' else 'day' end, v_day,
            v_start, v_duration, case when v_start is not null then false end, v_client)
    returning id into v_id;
    v_ids := v_ids || v_id;
    if v_day is null then v_inbox := v_inbox + 1; else v_days := v_days + 1; end if;
  end loop;

  perform app.assert_no_overlap(p_actor, v_since);

  return jsonb_build_object(
    'code', 'TASKS_CAPTURED',
    'message', case
      when v_inbox + v_days = 0 then 'Esas tareas ya estaban guardadas; no se duplicó nada.'
      when v_days = 0 then format('Guardé %s en tu Inbox.', case v_inbox when 1 then '1 tarea' else v_inbox || ' tareas' end)
      when v_inbox = 0 then format('Guardé %s con su día.', case v_days when 1 then '1 tarea' else v_days || ' tareas' end)
      else format('Guardé %s en tu Inbox y %s con su día.', v_inbox, v_days) end,
    'ids', to_jsonb(v_ids),
    'warnings', '[]'::jsonb);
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
               rings = case when v_start is null then null else coalesce(t.rings, false) end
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
    'warnings', v_warnings);
end $$;

-- Lists with a limit: inbox, later, candidates, find, deleted.
create or replace function app.op_list(p_actor uuid, p_kind text, p_args jsonb)
returns jsonb language plpgsql stable set search_path = pg_catalog, public, app, extensions as $$
declare
  v_limit int := least(greatest(coalesce((p_args ->> 'limit')::int, 20), 1), 50);
  v_offset int := greatest(coalesce(nullif(p_args ->> 'cursor', '')::int, 0), 0);
  v_day date;
  v_text text := nullif(btrim(coalesce(p_args ->> 'text', '')), '');
  v_id uuid;
  v_work boolean;
  v_total int;
  v_items jsonb;
begin
  if p_kind = 'candidates' then
    v_day := app.parse_date(p_args -> 'day', 'day');
    if v_day is null then
      perform app.reject('INVALID_INPUT', 'Falta el día (day) que se planifica.');
    end if;
    v_work := extract(isodow from v_day) between 1 and 5;
  end if;
  if p_args ->> 'id' is not null then
    begin
      v_id := (p_args ->> 'id')::uuid;
    exception when invalid_text_representation then
      v_id := '00000000-0000-0000-0000-000000000000';
    end;
  end if;
  if p_kind = 'find' then
    if v_text is null and v_id is null then
      perform app.reject('INVALID_INPUT', 'Para buscar, da un texto o un id.');
    end if;
    v_day := app.parse_date(p_args -> 'day', 'day');   -- only that day, if it comes
  end if;

  with base as (
    select t as task, t.created_at, t.day, t.completed_at, t.deleted_at,
      case p_kind
        when 'candidates' then case
          when t.place = 'day' and t.day = v_day then 1
          when v_work and exists (select 1 from public.areas a where a.id = t.area_id and a.is_work) then 2
          when t.place = 'day' then 3
          else 4 end
        else 0 end as grp
      from public.tasks t
     where t.user_id = p_actor and (t.deleted_at is not null) = (p_kind = 'deleted')
       and (v_id is null or t.id = v_id)
       and (v_text is null or strpos(extensions.unaccent(lower(t.title)), extensions.unaccent(lower(v_text))) > 0)
       and case p_kind
         when 'deleted' then true
         when 'inbox' then t.place = 'inbox' and t.completed_at is null
         when 'later' then t.place = 'later' and t.completed_at is null
         when 'candidates' then t.completed_at is null
           and (t.place = 'inbox' or (t.place = 'day' and t.day <= v_day))
         when 'find' then v_day is null or t.day = v_day
         else false end
  ), numbered as (
    select b.*, count(*) over () as total,
      row_number() over (order by
        b.grp,
        case when p_kind = 'find' then (b.completed_at is not null) end,
        case when p_kind = 'deleted' then b.deleted_at end desc,
        case when p_kind in ('inbox', 'later', 'find') then b.created_at end desc,
        b.day nulls last, b.created_at) as rn
      from base b
  )
  select coalesce(max(total), 0),
         coalesce(jsonb_agg(app.task_json(n.task)
                              || case when p_kind = 'candidates' then jsonb_build_object('group', n.grp) else '{}' end
                            order by rn) filter (where rn > v_offset and rn <= v_offset + v_limit), '[]')
    into v_total, v_items
    from numbered n;

  return jsonb_build_object(
    'items', v_items,
    'total', v_total,
    'next_cursor', case when v_offset + v_limit < v_total then (v_offset + v_limit)::text end);
end $$;

create or replace function app.on_new_user()
returns trigger language plpgsql security definer set search_path = pg_catalog, public as $$
begin
  insert into public.profiles (id, name) values (new.id, left(coalesce(new.raw_user_meta_data ->> 'name', ''), 80));
  -- The starting areas come with the account (raw_app_meta_data.areas, set
  -- only by whoever creates it by hand). Default: Trabajo and Personal.
  insert into public.areas (user_id, name, color, icon, position, is_work)
  select new.id, a ->> 'name', a ->> 'color', a ->> 'icon', n, coalesce((a ->> 'is_work')::boolean, false)
    from jsonb_array_elements(coalesce(new.raw_app_meta_data -> 'areas',
           '[{"name":"Trabajo","color":"blue","icon":"briefcase","is_work":true},
             {"name":"Personal","color":"purple","icon":"heart"}]'::jsonb)) with ordinality as x(a, n);
  return new;
end $$;

create or replace function app.run(p_actor uuid, p_op text, p_args jsonb)
returns jsonb language plpgsql volatile set search_path = pg_catalog, public, app as $$
declare
  v_args jsonb := coalesce(p_args, '{}');
  v_write boolean := p_op in ('capture', 'organize', 'complete', 'plan_day', 'invite', 'accept_invite', 'leave_duo', 'save_profile');
  -- Invitation codes leave no trace: these two are not stored for replay.
  v_store boolean := p_op not in ('invite', 'accept_invite');
  v_rid text := nullif(v_args ->> 'request_id', '');
  v_hash text;
  v_prev public.requests;
  v_since timestamptz;
  v_result jsonb;
  v_response jsonb;
  v_detail text;
  v_ids uuid[];
begin
  if p_actor is null or not exists (select 1 from public.profiles where id = p_actor) then
    raise exception 'unknown actor' using errcode = '28000';
  end if;

  if not v_write then
    begin
      v_result := case p_op
        when 'summary'    then app.op_summary(p_actor, v_args) || jsonb_build_object('streak', app.op_streak(p_actor, v_args))
        when 'streak'     then app.op_streak(p_actor, v_args)
        when 'day'        then app.op_day(p_actor, v_args)
        when 'inbox'      then app.op_list(p_actor, 'inbox', v_args)
        when 'later'      then app.op_list(p_actor, 'later', v_args)
        when 'candidates' then app.op_list(p_actor, 'candidates', v_args)
        when 'find'       then app.op_list(p_actor, 'find', v_args)
        when 'deleted'    then app.op_list(p_actor, 'deleted', v_args)
        when 'areas'      then app.op_areas(p_actor, v_args)
        when 'profile'    then app.op_profile(p_actor, v_args)
      end;
      if v_result is null then
        perform app.reject('INVALID_INPUT', format('No existe la operación "%s".', p_op));
      end if;
      v_response := jsonb_build_object('ok', true) || v_result;
    exception when sqlstate 'ISK01' then
      get stacked diagnostics v_detail = pg_exception_detail;
      v_response := jsonb_build_object('ok', false, 'changed', '[]'::jsonb) || v_detail::jsonb;
    when invalid_text_representation or numeric_value_out_of_range then
      v_response := jsonb_build_object('ok', false, 'code', 'INVALID_INPUT', 'changed', '[]'::jsonb,
        'message', 'Algún dato no tiene el formato esperado.');
    end;
    return v_response || app.dates(p_actor);
  end if;

  if not v_store then
    v_rid := null;
  elsif v_rid is null or char_length(v_rid) > 100 then
    return jsonb_build_object('ok', false, 'code', 'INVALID_INPUT',
             'message', 'Toda escritura lleva un request_id (el mismo si se reintenta).',
             'changed', '[]'::jsonb) || app.dates(p_actor);
  end if;

  -- One writer per person at a time. Read the clock only after this.
  -- Accepting an invitation touches two people: lock both, always in the
  -- same order, before looking at the invitation.
  perform 1 from public.profiles
   where id = p_actor
      or (p_op = 'accept_invite' and id = (select i.inviter from public.duo_invites i
                                             where i.code_hash = app.code_hash(v_args ->> 'code')))
   order by id for update;
  set constraints all deferred;

  delete from public.requests where user_id = p_actor and created_at < now() - interval '7 days';

  v_hash := md5(p_op || ':' || (v_args - 'request_id')::text);
  select * into v_prev from public.requests where user_id = p_actor and request_id = v_rid;
  if found then
    if v_prev.args_hash = v_hash then
      return app.live(p_actor, p_op, v_args, v_prev.response) || jsonb_build_object('replayed', true) || app.dates(p_actor);
    end if;
    return jsonb_build_object('ok', false, 'code', 'REQUEST_REUSED',
             'message', 'Ese request_id ya se usó para otro pedido. Usa uno nuevo.',
             'changed', '[]'::jsonb) || app.dates(p_actor);
  end if;

  v_since := clock_timestamp();
  begin
    v_result := case p_op
      when 'capture'  then app.op_capture(p_actor, v_args)
      when 'organize' then app.op_organize(p_actor, v_args)
      when 'complete' then app.op_complete(p_actor, v_args)
      when 'plan_day' then app.op_plan_day(p_actor, v_args)
      when 'invite' then app.op_invite(p_actor, v_args)
      when 'accept_invite' then app.op_accept_invite(p_actor, v_args)
      when 'leave_duo' then app.op_leave_duo(p_actor, v_args)
      when 'save_profile' then app.op_save_profile(p_actor, v_args)
    end;
    set constraints all immediate;

    if v_result ? 'ok' then
      v_response := v_result;
    else
    select coalesce(array_agg(x::uuid), '{}') into v_ids from jsonb_array_elements_text(v_result -> 'ids') x;
    v_response := jsonb_build_object(
      'ok', true,
      'code', v_result -> 'code',
      'message', v_result -> 'message',
      'changed', (select coalesce(jsonb_agg(app.task_json(t) order by t.updated_at), '[]')
                    from public.tasks t
                   where t.user_id = p_actor and (t.updated_at >= v_since or t.id = any(v_ids))),
      'warnings', coalesce(v_result -> 'warnings', '[]'));
    end if;
  exception
    when sqlstate 'ISK01' then
      get stacked diagnostics v_detail = pg_exception_detail;
      v_response := jsonb_build_object('ok', false, 'changed', '[]'::jsonb) || v_detail::jsonb;
    when exclusion_violation then
      v_response := jsonb_build_object('ok', false, 'code', 'TIME_CONFLICT', 'changed', '[]'::jsonb,
        'message', 'Ese rato ya está ocupado por otra tarea. No se guardó ningún cambio.',
        'options', jsonb_build_array('change_time', 'remove_time', 'cancel'));
    when check_violation or invalid_text_representation or numeric_value_out_of_range or invalid_parameter_value then
      v_response := jsonb_build_object('ok', false, 'code', 'INVALID_INPUT', 'changed', '[]'::jsonb,
        'message', 'Algún dato no tiene el formato esperado. No se guardó ningún cambio.');
  end;
  set constraints all deferred;

  -- A rejection changed nothing, so it is not remembered: the same call is
  -- looked at again, with things as they are then.
  if v_store and (v_response ->> 'ok')::boolean then
    insert into public.requests (user_id, request_id, op, args_hash, response)
    values (p_actor, v_rid, p_op, v_hash, v_response);
  end if;

  return app.live(p_actor, p_op, v_args, v_response) || app.dates(p_actor);
end $$;

-- Rejections remembered until today would still be repeated for 7 days.
delete from public.requests where not (response ->> 'ok')::boolean;

revoke all on all functions in schema app from public, anon, authenticated, service_role;
