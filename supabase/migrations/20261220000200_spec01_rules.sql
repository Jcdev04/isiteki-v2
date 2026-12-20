-- Spec 01 · The rules. Every rule lives here, once. The app and the
-- connector call the two entry points at the bottom; nothing else is
-- reachable from outside.
--
-- Shape of every answer (03-arquitectura.md, "La IA primero"):
--   ok, code, message (Spanish, Claude can repeat it), changed, warnings,
--   and on a rejection: conflict, options. Every answer also carries
--   today, tomorrow, timezone and server_time.

-- ===========================================================================
-- Small helpers
-- ===========================================================================

-- Raise a business rejection. `run` turns it into an answer and undoes
-- everything the call did.
create or replace function app.reject(p_code text, p_message text, p_extra jsonb default '{}')
returns void language plpgsql set search_path = pg_catalog as $$
begin
  raise exception using
    errcode = 'ISK01',
    message = p_code,
    detail  = (jsonb_build_object('code', p_code, 'message', p_message) || coalesce(p_extra, '{}'))::text;
end $$;

-- "3:00 pm" from minutes since midnight (1440 -> "12:00 am").
create or replace function app.fmt_min(p_min int)
returns text language sql immutable set search_path = pg_catalog as $$
  select ((((p_min / 60) % 24) + 11) % 12 + 1)::text || ':' || lpad((p_min % 60)::text, 2, '0')
         || case when (p_min / 60) % 24 < 12 then ' am' else ' pm' end
$$;

create or replace function app.minutes(p_time time)
returns int language sql immutable set search_path = pg_catalog as $$
  select (extract(epoch from p_time) / 60)::int
$$;

-- "domingo 20"
create or replace function app.fmt_day(p_day date)
returns text language sql immutable set search_path = pg_catalog as $$
  select (array['lunes','martes','miércoles','jueves','viernes','sábado','domingo'])[extract(isodow from p_day)::int]
         || ' ' || extract(day from p_day)::int::text
$$;

-- The person's wall clock, read at call time (clock_timestamp, not now()).
-- SQL tests can pin it with `set isiteki.fake_now`; that only works for the
-- postgres login, never for the app or the connector.
create or replace function app.local_now(p_actor uuid)
returns timestamp language sql volatile set search_path = pg_catalog, public as $$
  select coalesce(
    case when session_user = 'postgres' then nullif(current_setting('isiteki.fake_now', true), '')::timestamp end,
    clock_timestamp() at time zone p.timezone)
  from public.profiles p where p.id = p_actor
$$;

-- The same moment as an absolute instant, for confirmed_at.
create or replace function app.instant(p_actor uuid)
returns timestamptz language sql volatile set search_path = pg_catalog, public, app as $$
  select app.local_now(p.id) at time zone p.timezone from public.profiles p where p.id = p_actor
$$;

create or replace function app.dates(p_actor uuid)
returns jsonb language sql volatile set search_path = pg_catalog, public, app as $$
  select jsonb_build_object(
    'today', n::date,
    'tomorrow', (n::date + 1),
    'timezone', p.timezone,
    'server_time', to_char(n, 'YYYY-MM-DD"T"HH24:MI:SS'))
  from public.profiles p, lateral (select app.local_now(p.id) as n) x
  where p.id = p_actor
$$;

create or replace function app.parse_date(p_value jsonb, p_field text)
returns date language plpgsql immutable set search_path = pg_catalog, app as $$
begin
  if p_value is null or jsonb_typeof(p_value) = 'null' then
    return null;
  end if;
  if jsonb_typeof(p_value) <> 'string' or (p_value #>> '{}') !~ '^\d{4}-\d{2}-\d{2}$' then
    perform app.reject('INVALID_INPUT', format('%s va como fecha AAAA-MM-DD, por ejemplo 2026-12-24.', p_field));
  end if;
  return (p_value #>> '{}')::date;
exception when datetime_field_overflow or invalid_datetime_format then
  perform app.reject('INVALID_INPUT', format('%s no es una fecha válida.', p_field));
end $$;

create or replace function app.parse_time(p_value jsonb)
returns time language plpgsql immutable set search_path = pg_catalog, app as $$
begin
  if p_value is null or jsonb_typeof(p_value) = 'null' then
    return null;
  end if;
  if jsonb_typeof(p_value) <> 'string' or (p_value #>> '{}') !~ '^([01]\d|2[0-3]):[0-5]\d$' then
    perform app.reject('INVALID_INPUT', 'La hora va en formato de 24 horas, por ejemplo 15:00.');
  end if;
  return (p_value #>> '{}')::time;
end $$;

create or replace function app.check_duration(p_start time, p_duration int)
returns void language plpgsql immutable set search_path = pg_catalog, app as $$
begin
  if p_duration is null or p_duration < 30 or p_duration % 30 <> 0 then
    perform app.reject('INVALID_DURATION',
      'La duración va en bloques de 30 minutos: 30, 60, 90… Una tarea de 5 minutos va sin hora o reserva media hora.');
  end if;
  if p_start is not null and app.minutes(p_start) + p_duration > 1440 then
    perform app.reject('INVALID_DURATION', 'Elige una duración que termine hoy: un rato no pasa de medianoche.');
  end if;
end $$;

-- An area of the actor, or NOT_FOUND. Someone else's area answers exactly
-- like one that does not exist.
create or replace function app.own_area(p_actor uuid, p_value jsonb)
returns uuid language plpgsql stable set search_path = pg_catalog, public, app as $$
declare
  v_id uuid;
begin
  if p_value is null or jsonb_typeof(p_value) = 'null' then
    return null;
  end if;
  begin
    v_id := (p_value #>> '{}')::uuid;
  exception when invalid_text_representation then
    v_id := null;
  end;
  if v_id is null or not exists (select 1 from public.areas a where a.id = v_id and a.user_id = p_actor) then
    perform app.reject('NOT_FOUND', 'No encontré esa área. Mira las áreas con la vista "areas".');
  end if;
  return v_id;
end $$;

-- A task of the actor, locked, or NOT_FOUND.
create or replace function app.own_task(p_actor uuid, p_value text, p_include_deleted boolean default false)
returns public.tasks language plpgsql volatile set search_path = pg_catalog, public, app as $$
declare
  v_id uuid;
  v_task public.tasks;
begin
  begin
    v_id := p_value::uuid;
  exception when invalid_text_representation then
    v_id := null;
  end;
  select * into v_task from public.tasks t
   where t.id = v_id and t.user_id = p_actor
     and (p_include_deleted or t.deleted_at is null)
   for update;
  if not found then
    perform app.reject('NOT_FOUND',
      'No encontré esa tarea. Búscala con listar_tareas y el filtro "text", y usa su id.');
  end if;
  return v_task;
end $$;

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
    'position', t.position,
    'rings', coalesce(t.rings, false),
    'done', t.completed_at is not null,
    'deleted', t.deleted_at is not null)
$$;

-- Where a task is now, as a sentence: "quedó para el domingo 20 a las 3:00 pm".
create or replace function app.describe(t public.tasks)
returns text language sql stable set search_path = pg_catalog, app as $$
  select format('"%s" ', t.title) || case
    when t.deleted_at is not null then 'quedó eliminada (se puede recuperar).'
    when t.completed_at is not null then 'quedó hecha.'
    when t.place = 'inbox' then 'quedó en el Inbox.'
    when t.place = 'later' then 'quedó en Para después.'
    else 'quedó para el ' || app.fmt_day(t.day)
         || coalesce(' a las ' || app.fmt_min(app.minutes(t.start_time)), '')
         || coalesce(', como elegida ' || t.position, '')
         || '.'
  end
$$;

-- ===========================================================================
-- One thing at a time
-- ===========================================================================

-- Another pending timed task of the same day that overlaps p_task.
create or replace function app.find_overlap(p_actor uuid, p_task uuid)
returns public.tasks language sql stable set search_path = pg_catalog, public as $$
  select o.* from public.tasks o join public.tasks t on t.id = p_task
   where o.user_id = p_actor and o.id <> t.id
     and o.place = 'day' and o.day = t.day
     and o.start_time is not null and o.completed_at is null and o.deleted_at is null
     and t.start_time is not null and t.completed_at is null and t.deleted_at is null
     and tsrange(o.day + o.start_time, o.day + o.start_time + make_interval(mins => o.duration_min::int), '[)')
      && tsrange(t.day + t.start_time, t.day + t.start_time + make_interval(mins => t.duration_min::int), '[)')
   order by o.start_time
   limit 1
$$;

-- Checked on the final result of the whole call: a swap of two times is fine.
create or replace function app.assert_no_overlap(p_actor uuid, p_since timestamptz)
returns void language plpgsql volatile set search_path = pg_catalog, public, app as $$
declare
  v_id uuid;
  o public.tasks;
begin
  for v_id in
    select t.id from public.tasks t
     where t.user_id = p_actor and t.updated_at >= p_since
       and t.start_time is not null and t.completed_at is null and t.deleted_at is null
  loop
    o := app.find_overlap(p_actor, v_id);
    if o.id is not null then
      perform app.reject('TIME_CONFLICT',
        format('"%s" ocupa de %s a %s. No se guardó ningún cambio.', o.title,
               app.fmt_min(app.minutes(o.start_time)),
               app.fmt_min(app.minutes(o.start_time) + o.duration_min)),
        jsonb_build_object(
          'conflict', jsonb_build_object('id', o.id, 'title', o.title, 'day', o.day,
                                         'start_time', left(o.start_time::text, 5),
                                         'duration_min', o.duration_min),
          'options', jsonb_build_array('change_time', 'remove_time', 'cancel')));
    end if;
  end loop;
end $$;

-- ===========================================================================
-- Positions: the one function that orders the plan of a day
-- ===========================================================================

-- Close the gaps: chosen pending tasks of a day become 1, 2, 3 in order.
create or replace function app.renumber(p_actor uuid, p_day date)
returns void language sql volatile set search_path = pg_catalog, public as $$
  update public.tasks t set position = r.rn
    from (select id, row_number() over (order by position, updated_at) as rn
            from public.tasks
           where user_id = p_actor and day = p_day and position is not null) r
   where t.id = r.id and t.position is distinct from r.rn
$$;

-- Put a pending task of p_day at position p_want (or last), pushing the
-- next ones down. Returns the position taken, or null if 3 are chosen.
create or replace function app.insert_at(p_actor uuid, p_task uuid, p_day date, p_want int)
returns int language plpgsql volatile set search_path = pg_catalog, public, app as $$
declare
  v_count int;
  v_pos int;
begin
  perform app.renumber(p_actor, p_day);
  select count(*) into v_count from public.tasks
   where user_id = p_actor and day = p_day and position is not null and id <> p_task;
  if v_count >= 3 then
    return null;
  end if;
  v_pos := least(greatest(coalesce(p_want, v_count + 1), 1), v_count + 1);
  update public.tasks set position = position + 1
   where user_id = p_actor and day = p_day and position >= v_pos and id <> p_task;
  update public.tasks set position = v_pos where id = p_task;
  return v_pos;
end $$;

create or replace function app.alarm_warning(t public.tasks)
returns text language sql immutable set search_path = pg_catalog as $$
  select case when coalesce(t.rings, false)
    then format('"%s" tenía alarma. Abre Isiteki para actualizar la alarma del teléfono.', t.title) end
$$;

-- ===========================================================================
-- Writes. Each returns {code, message, warnings, ids?}; `run` adds the rest.
-- ===========================================================================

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
    v_client := coalesce(nullif(v_item ->> 'client_id', ''), (p_args ->> 'request_id') || '#' || v_i);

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
    update public.tasks set last_position = null where id = t.id;
  end if;

  select * into t from public.tasks where id = t.id;
  return jsonb_build_object(
    'code', case when v_done then 'TASK_COMPLETED' else 'TASK_REOPENED' end,
    'message', case when v_done then format('"%s" quedó hecha.', t.title)
                    else replace(app.describe(t), 'quedó', 'volvió a pendientes:') end,
    'ids', jsonb_build_array(t.id),
    'warnings', v_warnings);
end $$;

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
    'warnings', '[]'::jsonb);
end $$;

-- ===========================================================================
-- Reads
-- ===========================================================================

-- Tasks of a day in plan order: chosen 1-3 (done ones keep their place),
-- then noted ones, timed first by time.
create or replace function app.day_tasks(p_actor uuid, p_day date)
returns jsonb language sql stable set search_path = pg_catalog, public, app as $$
  select coalesce(jsonb_agg(app.task_json(t) order by
           (coalesce(t.position, case when t.completed_at is not null then t.last_position end) is null),
           coalesce(t.position, t.last_position),
           t.start_time nulls last, t.created_at), '[]')
    from public.tasks t
   where t.user_id = p_actor and t.place = 'day' and t.day = p_day and t.deleted_at is null
$$;

create or replace function app.day_status(p_actor uuid, p_day date)
returns text language sql stable set search_path = pg_catalog, public as $$
  select case
    when exists (select 1 from public.tasks t where t.user_id = p_actor and t.day = p_day
                  and t.position is not null) then 'con_plan'
    when exists (select 1 from public.tasks t where t.user_id = p_actor and t.day = p_day
                  and t.completed_at is not null and t.last_position is not null and t.deleted_at is null) then 'listo'
    else 'sin_plan' end
$$;

create or replace function app.confirmation(p_actor uuid, p_day date)
returns jsonb language sql stable set search_path = pg_catalog, public as $$
  select coalesce(
    (select jsonb_build_object('confirmed', true, 'confirmed_at', dp.confirmed_at, 'rest', dp.rest)
       from public.day_plans dp where dp.user_id = p_actor and dp.day = p_day),
    jsonb_build_object('confirmed', false, 'confirmed_at', null, 'rest', false))
$$;

create or replace function app.chosen(p_actor uuid, p_day date)
returns jsonb language sql stable set search_path = pg_catalog, public, app as $$
  select coalesce(jsonb_agg(app.task_json(t) order by t.position), '[]')
    from public.tasks t where t.user_id = p_actor and t.day = p_day and t.position is not null
$$;

-- Free stretches of a day where `p_duration` fits whole. Today starts at the
-- next half hour. (Habit times join this in spec 06.)
create or replace function app.free_slots(p_actor uuid, p_day date, p_duration int)
returns jsonb language plpgsql stable set search_path = pg_catalog, public, app as $$
declare
  v_now timestamp := app.local_now(p_actor);
  v_cursor int := 0;
  v_slots jsonb := '[]';
  r record;
begin
  if p_day < v_now::date then
    return '[]';
  end if;
  if p_day = v_now::date then
    v_cursor := ((app.minutes(v_now::time) + 29) / 30) * 30;
  end if;
  for r in
    select app.minutes(t.start_time) as s, app.minutes(t.start_time) + t.duration_min as e
      from public.tasks t
     where t.user_id = p_actor and t.place = 'day' and t.day = p_day and t.start_time is not null
       and t.completed_at is null and t.deleted_at is null
     order by t.start_time
  loop
    if r.s - v_cursor >= p_duration then
      v_slots := v_slots || jsonb_build_object('start', app.fmt_hhmm(v_cursor), 'end', app.fmt_hhmm(r.s));
    end if;
    v_cursor := greatest(v_cursor, r.e);
  end loop;
  if 1440 - v_cursor >= p_duration then
    v_slots := v_slots || jsonb_build_object('start', app.fmt_hhmm(v_cursor), 'end', app.fmt_hhmm(1440));
  end if;
  return v_slots;
end $$;

create or replace function app.fmt_hhmm(p_min int)
returns text language sql immutable set search_path = pg_catalog as $$
  select lpad((p_min / 60)::text, 2, '0') || ':' || lpad((p_min % 60)::text, 2, '0')
$$;

create or replace function app.op_day(p_actor uuid, p_args jsonb)
returns jsonb language plpgsql stable set search_path = pg_catalog, public, app as $$
declare
  v_day date := app.parse_date(p_args -> 'day', 'day');
  v_duration int;
begin
  if v_day is null then
    perform app.reject('INVALID_INPUT', 'Falta el día (day), por ejemplo 2026-12-24.');
  end if;
  if p_args ? 'duration_min' and jsonb_typeof(p_args -> 'duration_min') <> 'null' then
    v_duration := (p_args ->> 'duration_min')::int;
    perform app.check_duration(null, v_duration);
  end if;
  return jsonb_build_object(
    'day', v_day,
    'name', app.fmt_day(v_day),
    'confirmation', app.confirmation(p_actor, v_day),
    'status', app.day_status(p_actor, v_day),
    'tasks', app.day_tasks(p_actor, v_day),
    'free_slots', case when v_duration is not null then app.free_slots(p_actor, v_day, v_duration) end);
end $$;

create or replace function app.op_summary(p_actor uuid, p_args jsonb)
returns jsonb language plpgsql stable set search_path = pg_catalog, public, app as $$
declare
  v_today date := app.local_now(p_actor)::date;
begin
  return jsonb_build_object(
    'next_days', (select jsonb_agg(jsonb_build_object('day', d::date, 'name', app.fmt_day(d::date)) order by d)
                    from generate_series(v_today, v_today + 6, interval '1 day') d),
    'focus', (select app.task_json(t) from public.tasks t
               where t.user_id = p_actor and t.day = v_today and t.position is not null
               order by t.position limit 1),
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
    'inbox_count', (select count(*) from public.tasks t where t.user_id = p_actor and t.place = 'inbox'
                      and t.completed_at is null and t.deleted_at is null),
    'later_count', (select count(*) from public.tasks t where t.user_id = p_actor and t.place = 'later'
                      and t.completed_at is null and t.deleted_at is null));
end $$;

-- Lists with a limit: inbox, later, candidates, find.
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
  if p_kind in ('find', 'deleted') and p_args ? 'id' then
    begin
      v_id := (p_args ->> 'id')::uuid;
    exception when invalid_text_representation then
      v_id := '00000000-0000-0000-0000-000000000000';
    end;
  end if;
  if p_kind = 'find' and v_text is null and v_id is null then
    perform app.reject('INVALID_INPUT', 'Para buscar, da un texto o un id.');
  end if;

  with base as (
    select t as task, t.created_at, t.day, t.completed_at,
      case p_kind
        when 'candidates' then case
          when t.place = 'day' and t.day = v_day then 1
          when v_work and exists (select 1 from public.areas a where a.id = t.area_id and a.is_work) then 2
          when t.place = 'day' then 3
          else 4 end
        else 0 end as grp
      from public.tasks t
     where t.user_id = p_actor and (t.deleted_at is not null) = (p_kind = 'deleted')
       and case p_kind
         when 'deleted' then (v_id is null or t.id = v_id)
           and (v_text is null or extensions.unaccent(lower(t.title)) like
                '%' || extensions.unaccent(lower(v_text)) || '%')
         when 'inbox' then t.place = 'inbox' and t.completed_at is null
         when 'later' then t.place = 'later' and t.completed_at is null
         when 'candidates' then t.completed_at is null
           and (t.place = 'inbox' or (t.place = 'day' and t.day <= v_day))
         when 'find' then (v_id is null or t.id = v_id)
           and (v_text is null or extensions.unaccent(lower(t.title)) like
                '%' || extensions.unaccent(lower(v_text)) || '%')
         else false end
  ), numbered as (
    select b.*, count(*) over () as total,
      row_number() over (order by
        b.grp,
        case when p_kind = 'find' then (b.completed_at is not null) end,
        case when p_kind in ('inbox', 'later', 'find', 'deleted') then b.created_at end desc,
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

create or replace function app.op_areas(p_actor uuid, p_args jsonb)
returns jsonb language sql stable set search_path = pg_catalog, public as $$
  select jsonb_build_object('areas', coalesce(jsonb_agg(jsonb_build_object(
           'id', a.id, 'name', a.name, 'color', a.color, 'icon', a.icon,
           'position', a.position, 'is_work', a.is_work) order by a.position), '[]'))
    from public.areas a where a.user_id = p_actor
$$;

create or replace function app.op_profile(p_actor uuid, p_args jsonb)
returns jsonb language sql stable set search_path = pg_catalog, public as $$
  select jsonb_build_object('profile', jsonb_build_object('name', p.name, 'timezone', p.timezone))
    from public.profiles p where p.id = p_actor
$$;

-- ===========================================================================
-- run: the single dispatcher. Locks, replays retries, undoes rejections.
-- ===========================================================================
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
    when check_violation or invalid_text_representation or numeric_value_out_of_range then
      v_response := jsonb_build_object('ok', false, 'code', 'INVALID_INPUT', 'changed', '[]'::jsonb,
        'message', 'Algún dato no tiene el formato esperado. No se guardó ningún cambio.');
  end;
  set constraints all deferred;

  if v_store then
    insert into public.requests (user_id, request_id, op, args_hash, response)
    values (p_actor, v_rid, p_op, v_hash, v_response);
  end if;

  return app.live(p_actor, p_op, v_args, v_response) || app.dates(p_actor);
end $$;

-- ===========================================================================
-- Accounts and keys (run by hand from the admin terminal only)
-- ===========================================================================

-- New account: profile and the starting areas.
create or replace function app.on_new_user()
returns trigger language plpgsql security definer set search_path = pg_catalog, public as $$
begin
  insert into public.profiles (id, name) values (new.id, coalesce(new.raw_user_meta_data ->> 'name', ''));
  -- The starting areas come with the account (raw_app_meta_data.areas, set
  -- only by whoever creates it by hand). Default: Trabajo and Personal.
  insert into public.areas (user_id, name, color, icon, position, is_work)
  select new.id, a ->> 'name', a ->> 'color', a ->> 'icon', n, coalesce((a ->> 'is_work')::boolean, false)
    from jsonb_array_elements(coalesce(new.raw_app_meta_data -> 'areas',
           '[{"name":"Trabajo","color":"blue","icon":"briefcase","is_work":true},
             {"name":"Personal","color":"purple","icon":"heart"}]'::jsonb)) with ordinality as x(a, n);
  return new;
end $$;
create trigger on_auth_user_created after insert on auth.users
  for each row execute function app.on_new_user();

-- A new isk_ key. Shown once; only its SHA-256 is stored.
create or replace function app.issue_key(p_user uuid)
returns text language plpgsql volatile set search_path = pg_catalog, public, extensions as $$
declare
  v_key text := 'isk_' || encode(extensions.gen_random_bytes(32), 'hex');
begin
  insert into public.mcp_tokens (user_id, token_hash) values (p_user, sha256(convert_to(v_key, 'UTF8')));
  return v_key;
end $$;

create or replace function app.revoke_keys(p_user uuid)
returns int language sql volatile set search_path = pg_catalog, public as $$
  with r as (update public.mcp_tokens set revoked_at = now()
              where user_id = p_user and revoked_at is null returning 1)
  select count(*)::int from r
$$;

create or replace function app.key_owner(p_key text)
returns uuid language sql stable set search_path = pg_catalog, public as $$
  select k.user_id from public.mcp_tokens k
   where p_key like 'isk\_%' and k.token_hash = sha256(convert_to(p_key, 'UTF8')) and k.revoked_at is null
$$;

-- ===========================================================================
-- Entry points. Nobody passes "who" as an argument.
-- ===========================================================================

-- The app: the actor is the signed-in session.
create or replace function public.isiteki(op text, args jsonb default '{}')
returns jsonb language plpgsql volatile security definer set search_path = pg_catalog, public, app as $$
begin
  if auth.uid() is null then
    raise exception 'not signed in' using errcode = '28000';
  end if;
  return app.run(auth.uid(), op, args);
end $$;

-- The connector: the actor comes only from a verified isk_ key.
-- Returns null when the key is missing, wrong or revoked (the function
-- answers 401 before touching any data).
create or replace function public.isiteki_mcp(key text, op text, args jsonb default '{}')
returns jsonb language plpgsql volatile security definer set search_path = pg_catalog, public, app as $$
declare
  v_actor uuid := app.key_owner(key);
begin
  if v_actor is null then
    return null;
  end if;
  if op = 'whoami' then
    return jsonb_build_object('ok', true);
  end if;
  return app.run(v_actor, op, args);
end $$;

-- ===========================================================================
-- Privileges: internal functions are closed; each entry point is open only
-- to who needs it.
-- ===========================================================================
revoke all on all functions in schema app from public, anon, authenticated, service_role;
alter default privileges in schema app revoke execute on functions from public, anon, authenticated, service_role;

revoke all on function public.isiteki(text, jsonb) from public, anon, service_role;
grant execute on function public.isiteki(text, jsonb) to authenticated;

revoke all on function public.isiteki_mcp(text, text, jsonb) from public, anon, authenticated;
grant execute on function public.isiteki_mcp(text, text, jsonb) to service_role;
