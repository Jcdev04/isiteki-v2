-- The person's own areas: a new one, another name, color or icon, or none.
-- Spec 07, asked for again by Jesús on December 30, 2026.
--   {name, color, icon}          a new one, at the end
--   {id, name?, color?, icon?}   what does not come stays as it was
--   {id, delete: true}           its tasks stay, without an area
create or replace function app.op_save_area(p_actor uuid, p_args jsonb)
returns jsonb language plpgsql volatile set search_path = pg_catalog, public, app as $$
declare
  v_id uuid := (p_args ->> 'id')::uuid;
  v_delete boolean := coalesce((p_args ->> 'delete')::boolean, false);
  v_name text := btrim(p_args ->> 'name');
  v_said text;
  a public.areas;
begin
  if v_id is not null then
    select * into a from public.areas where id = v_id and user_id = p_actor;
    if not found then
      perform app.reject('NOT_FOUND', 'Esa área ya no está.');
    end if;
  elsif v_delete then
    perform app.reject('INVALID_INPUT', 'Falta decir qué área se elimina.');
  end if;

  if v_delete then
    -- Its tasks first, the done and the deleted ones too: none is lost with it.
    update public.tasks set area_id = null where user_id = p_actor and area_id = v_id;
    delete from public.areas where id = v_id and user_id = p_actor;
    v_said := format('Área eliminada: %s. Sus tareas siguen, sin área.', a.name);
  else
    if v_id is null or p_args ? 'name' then
      if char_length(coalesce(v_name, '')) not between 1 and 30 then
        perform app.reject('INVALID_INPUT', 'El nombre de un área va de 1 a 30 letras.');
      end if;
      if exists (select 1 from public.areas x where x.user_id = p_actor and lower(btrim(x.name)) = lower(v_name) and x.id is distinct from v_id) then
        perform app.reject('INVALID_INPUT', format('Ya tienes un área llamada "%s".', v_name));
      end if;
    end if;
    if coalesce(p_args ->> 'color', a.color, '') <> all (array['blue', 'orange', 'green', 'purple', 'pink', 'teal'])
       or coalesce(p_args ->> 'icon', a.icon, '') <> all (array['briefcase', 'rocket', 'coin', 'heart', 'home', 'book']) then
      perform app.reject('INVALID_INPUT', 'Ese color o ese ícono no está entre los que hay.');
    end if;
    if v_id is null then
      if (select count(*) from public.areas where user_id = p_actor) >= 6 then
        perform app.reject('INVALID_INPUT', 'Ya tienes 6 áreas, que es lo máximo. Cambia o elimina una.');
      end if;
      insert into public.areas (user_id, name, color, icon, position)
      values (p_actor, v_name, p_args ->> 'color', p_args ->> 'icon',
              (select min(n) from generate_series(1, 6) n where n not in (select x.position from public.areas x where x.user_id = p_actor)));
      v_said := format('Área creada: %s.', v_name);
    else
      update public.areas set name = coalesce(v_name, name), color = coalesce(p_args ->> 'color', color), icon = coalesce(p_args ->> 'icon', icon)
       where id = v_id and user_id = p_actor;
      v_said := 'Área guardada.';
    end if;
  end if;
  return jsonb_build_object('ok', true, 'code', 'AREA_SAVED', 'message', v_said, 'changed', '[]'::jsonb, 'warnings', '[]'::jsonb)
         || app.op_areas(p_actor, '{}');
end $$;

-- The same as before, plus the write 'save_area'.
create or replace function app.run(p_actor uuid, p_op text, p_args jsonb)
returns jsonb language plpgsql volatile set search_path = pg_catalog, public, app as $$
declare
  v_args jsonb := coalesce(p_args, '{}');
  v_write boolean := p_op in ('capture', 'organize', 'complete', 'plan_day', 'invite', 'accept_invite', 'leave_duo', 'save_profile', 'focus', 'save_area');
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
        when 'alarms'     then app.op_alarms(p_actor)
        when 'week'       then app.op_week(p_actor, v_args)
        when 'home'       then app.op_home(p_actor)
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
      when 'focus' then app.op_focus(p_actor, v_args)
      when 'save_area' then app.op_save_area(p_actor, v_args)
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

revoke all on all functions in schema app from public, anon, authenticated, service_role;
