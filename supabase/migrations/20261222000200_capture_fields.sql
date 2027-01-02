-- Capturing refuses a field it does not know (spec 01, "Campos"), as organizing already does.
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
    -- A field that does not exist is refused, never dropped in silence: whoever
    -- sent "fecha" instead of "day" must know the day was not kept.
    select string_agg(e.key, ', ' order by e.key) into v_extra
      from jsonb_each(v_item) e
     where jsonb_typeof(e.value) <> 'null'
       and e.key <> all (array['title', 'area_id', 'day', 'start_time', 'duration_min', 'client_id']);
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

revoke all on all functions in schema app from public, anon, authenticated, service_role;
