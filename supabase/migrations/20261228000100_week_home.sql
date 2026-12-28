-- Spec 08, part B: one single order for every list (priority, hour, oldest),
-- the week, and one reading with everything the app shows. "Para después" is
-- no longer offered: what is there is seen in the Inbox. No data is changed.

create or replace function app.day_tasks(p_actor uuid, p_day date)
returns jsonb language sql stable set search_path = pg_catalog, public, app as $$
  select coalesce(jsonb_agg(app.task_json(t) order by
           (t.completed_at is not null), t.priority, t.start_time nulls last, t.created_at, t.id), '[]')
    from public.tasks t
   where t.user_id = p_actor and t.place = 'day' and t.day = p_day and t.deleted_at is null
$$;

-- Seven days from Monday. A task counts as done on the day it was finished,
-- by the person's clock, not on the day it was noted for.
create or replace function app.op_week(p_actor uuid, p_args jsonb)
returns jsonb language plpgsql stable set search_path = pg_catalog, public, app as $$
declare
  v_tz text := (select timezone from public.profiles where id = p_actor);
  v_start date := date_trunc('week', coalesce(app.parse_date(p_args -> 'day', 'day'), app.local_now(p_actor)::date))::date;
begin
  return (
    with done as (
      select t.area_id, (t.completed_at at time zone v_tz)::date as day
        from public.tasks t
       where t.user_id = p_actor and t.deleted_at is null
         and t.completed_at >= v_start::timestamp at time zone v_tz
         and t.completed_at < (v_start + 7)::timestamp at time zone v_tz)
    select jsonb_build_object(
      'start', v_start,
      'end', v_start + 6,
      'days', (select jsonb_agg(jsonb_build_object(
                 'day', d::date,
                 'name', app.fmt_day(d::date),
                 'confirmation', app.confirmation(p_actor, d::date),
                 'tasks', (select coalesce(jsonb_agg(app.task_json(t) order by t.priority, t.start_time nulls last, t.created_at, t.id), '[]')
                             from public.tasks t
                            where t.user_id = p_actor and t.place = 'day' and t.day = d::date
                              and t.completed_at is null and t.deleted_at is null),
                 'done_count', (select count(*) from done where done.day = d::date)) order by d)
                 from generate_series(v_start, v_start + 6, interval '1 day') d),
      'done_count', (select count(*) from done),
      'done_by_area', (select coalesce(jsonb_agg(jsonb_build_object('area_id', x.area_id, 'area', a.name, 'count', x.n)
                                                 order by x.n desc, a.name nulls last), '[]')
                         from (select area_id, count(*) as n from done group by area_id) x
                         left join public.areas a on a.id = x.area_id)));
end $$;

-- Everything the app shows, in one trip: before it was at least seven, one after another.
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
    'week', app.op_week(p_actor, '{}'))
$$;

-- The same as before, with the first one of today by the same order as the lists, and the Inbox with what was in "Para después".
create or replace function app.op_summary(p_actor uuid, p_args jsonb)
returns jsonb language plpgsql stable set search_path = pg_catalog, public, app as $$
declare
  v_today date := app.local_now(p_actor)::date;
begin
  return jsonb_build_object(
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

-- The same as before; the Inbox also brings what was in "Para después".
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
         when 'inbox' then t.place in ('inbox', 'later') and t.completed_at is null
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

-- The same as before, plus the readings 'week' and 'home'.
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
