-- Spec 16: what Claude was missing to hold the five conversations of Jesús.
--   context    his priorities, in his words, read at the start of any chat
--   now        what to do at this moment, and how long there is for it
--   review     what was chosen for each day against what was done
--   focus_now  start or end a focus without knowing how a device counts it

-- ---------------------------------------------------------------------------
-- What was chosen for each day. The position of a task goes away when it is
-- moved to another day, so what was chosen and not done left no trace.
-- ---------------------------------------------------------------------------
create table public.day_picks (
  user_id  uuid not null references public.profiles (id) on delete cascade,
  day      date not null,
  task_id  uuid not null references public.tasks (id) on delete cascade,
  primary key (user_id, day, task_id)
);
create index day_picks_task on public.day_picks (task_id);
alter table public.day_picks enable row level security;
revoke all on public.day_picks from anon, authenticated;

-- What is still known of the days before.
insert into public.day_picks (user_id, day, task_id)
select user_id, day, id from public.tasks
 where place = 'day' and deleted_at is null and (position is not null or last_position is not null);

create or replace function app.keep_pick() returns trigger
language plpgsql set search_path = pg_catalog, public, app as $$
begin
  if tg_op = 'UPDATE' and old.position is not null and new.completed_at is null and new.deleted_at is null
     and (new.position is null or new.day is distinct from old.day) then
    -- Taken out before the day is over is a change of plan. Moved to another day on its own day, it was chosen and not done.
    delete from public.day_picks where user_id = old.user_id and day = old.day and task_id = old.id
       and old.day >= app.local_now(old.user_id)::date + case when new.day is distinct from old.day then 1 else 0 end;
  end if;
  if new.position is not null then
    insert into public.day_picks (user_id, day, task_id) values (new.user_id, new.day, new.id) on conflict do nothing;
  end if;
  return null;
end $$;
create trigger tasks_keep_pick after insert or update of position, day on public.tasks
  for each row execute function app.keep_pick();

-- ---------------------------------------------------------------------------
-- The context (spec 05)
-- ---------------------------------------------------------------------------
create or replace function app.context_of(p_actor uuid)
returns text language sql stable set search_path = pg_catalog, public as $$
  select context from public.profiles where id = p_actor
$$;

create or replace function app.op_profile(p_actor uuid, p_args jsonb)
returns jsonb language sql stable set search_path = pg_catalog, public as $$
  select jsonb_build_object('profile', jsonb_build_object('name', p.name, 'timezone', p.timezone, 'antivision', p.antivision, 'context', p.context))
    from public.profiles p where p.id = p_actor
$$;

-- The name, the antivision, the context: only what comes.
create or replace function app.op_save_profile(p_actor uuid, p_args jsonb)
returns jsonb language plpgsql volatile set search_path = pg_catalog, public, app as $$
declare
  v_name text := btrim(coalesce(p_args ->> 'name', ''));
  v_anti text := btrim(p_args ->> 'antivision');
  v_context text := btrim(p_args ->> 'context');
begin
  if (p_args ? 'name' or (v_anti is null and v_context is null)) and char_length(v_name) not between 1 and 80 then
    perform app.reject('INVALID_INPUT', 'El nombre va de 1 a 80 caracteres.');
  end if;
  if char_length(v_anti) > 240 then
    perform app.reject('INVALID_INPUT', 'Tu antivisión va hasta 240 caracteres.');
  end if;
  if char_length(v_context) > 4000 then
    perform app.reject('INVALID_INPUT', format('El contexto va hasta 4000 caracteres y este tiene %s. Resúmelo.', char_length(v_context)));
  end if;
  update public.profiles set name = case when p_args ? 'name' then v_name else name end,
         antivision = coalesce(v_anti, antivision), context = coalesce(v_context, context) where id = p_actor;
  return jsonb_build_object('ok', true, 'code', 'PROFILE_SAVED', 'changed', '[]'::jsonb, 'warnings', '[]'::jsonb,
    'message', case when p_args ? 'name' then format('Tu nombre quedó como %s.', v_name) else 'Guardado.' end) || app.op_profile(p_actor, '{}');
end $$;

-- The same as before, without the context: the phone asks for this every 15 minutes and does not show it.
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
    'profile', (app.op_profile(p_actor, '{}') -> 'profile') - 'context',
    'alarms', app.op_alarms(p_actor) -> 'items',
    'focus', jsonb_build_object('current', app.focus_current(p_actor),
                                'today_sec', app.focus_seconds(p_actor, app.local_now(p_actor)::date, app.local_now(p_actor)::date),
                                'by_task', app.focus_by_task(p_actor)),
    'week', app.op_week(p_actor, '{}'))
$$;

-- ---------------------------------------------------------------------------
-- Focus, said in words: a device sends its whole state (op_focus); Claude
-- only says which task and how long.
-- ---------------------------------------------------------------------------
create or replace function app.focus_brief(p_actor uuid)
returns jsonb language sql stable set search_path = pg_catalog, public, app as $$
  select jsonb_build_object('title', coalesce(t.title, 'Enfoque'), 'task_id', f.task_id, 'phase', f.phase,
           'paused', f.left_sec is not null and f.phase <> 'ready',
           'worked_min', app.focus_worked(f, x.n) / 60,
           'left_min', case when f.phase <> 'ready' then greatest(0, ceil(coalesce(f.left_sec, extract(epoch from f.ends_at - x.n)) / 60.0))::int end)
    from public.focus_sessions f left join public.tasks t on t.id = f.task_id cross join (select app.now_of(p_actor) as n) x
   where f.user_id = p_actor and f.ended_at is null
$$;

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
    -- The one that was open is closed there, with its time.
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

-- What stayed behind, the oldest first.
create or replace function app.stuck(p_actor uuid, p_limit int)
returns jsonb language sql stable set search_path = pg_catalog, public, app as $$
  select coalesce(jsonb_agg(app.task_json(x.task) || jsonb_build_object('days_late', x.late) order by x.late desc, x.created_at), '[]')
    from (select t as task, t.created_at, n.today - t.day as late
            from public.tasks t cross join (select app.local_now(p_actor)::date as today) n
           where t.user_id = p_actor and t.place = 'day' and t.day < n.today and t.completed_at is null and t.deleted_at is null
           order by t.day, t.created_at limit p_limit) x
$$;

-- ---------------------------------------------------------------------------
-- What do I do now
-- ---------------------------------------------------------------------------
create or replace function app.op_now(p_actor uuid)
returns jsonb language plpgsql stable set search_path = pg_catalog, public, app as $$
declare
  v_now timestamp := date_trunc('minute', app.local_now(p_actor));
  v_today date := v_now::date;
  v_next public.tasks;
begin
  select * into v_next from public.tasks t
   where t.user_id = p_actor and t.place = 'day' and t.day = v_today and t.completed_at is null and t.deleted_at is null
     and v_today + t.start_time > v_now
   order by t.start_time, t.priority limit 1;
  return jsonb_build_object(
    'now', to_char(v_now, 'HH24:MI'),
    'tasks', (select coalesce(jsonb_agg(app.task_json(t) order by t.priority, t.start_time nulls last, t.created_at, t.id), '[]')
                from public.tasks t
               where t.user_id = p_actor and t.place = 'day' and t.day = v_today and t.completed_at is null and t.deleted_at is null),
    -- What was put at this very moment.
    'happening', (select coalesce(jsonb_agg(app.task_json(t) order by t.priority, t.start_time), '[]')
                    from public.tasks t
                   where t.user_id = p_actor and t.place = 'day' and t.day = v_today and t.completed_at is null and t.deleted_at is null
                     and v_now >= v_today + t.start_time and v_now < v_today + t.start_time + make_interval(mins => t.duration_min)),
    'next_timed', case when v_next.id is not null then app.task_json(v_next) end,
    'minutes_until_next', case when v_next.id is not null then (extract(epoch from v_today + v_next.start_time - v_now) / 60)::int end,
    'overdue', app.stuck(p_actor, 5),
    'overdue_count', (select count(*) from public.tasks t where t.user_id = p_actor and t.place = 'day' and t.day < v_today
                        and t.completed_at is null and t.deleted_at is null),
    'focus_session', app.focus_brief(p_actor),
    'context', app.context_of(p_actor));
end $$;

-- ---------------------------------------------------------------------------
-- How am I doing: one week, from Monday, up to today
-- ---------------------------------------------------------------------------
create or replace function app.op_review(p_actor uuid, p_args jsonb)
returns jsonb language plpgsql stable set search_path = pg_catalog, public, app as $$
declare
  v_tz text := (select timezone from public.profiles where id = p_actor);
  v_today date := app.local_now(p_actor)::date;
  v_start date := date_trunc('week', coalesce(app.parse_date(p_args -> 'day', 'day'), v_today))::date;
  v_end date := least(v_start + 6, v_today);
begin
  if v_start > v_today then
    perform app.reject('INVALID_INPUT', 'Esa semana todavía no empieza. Para verla, usa la vista "semana".');
  end if;
  return (
    with picks as (
      select k.day, t.id, t.title, t.completed_at is not null as done, (t.completed_at at time zone v_tz)::date as done_on, t.day as now_on
        from public.day_picks k join public.tasks t on t.id = k.task_id
       where k.user_id = p_actor and k.day between v_start and v_end and t.deleted_at is null
    ), done as (
      select t.id, t.title, t.area_id, t.completed_at, (t.completed_at at time zone v_tz)::date as day
        from public.tasks t
       where t.user_id = p_actor and t.deleted_at is null
         and t.completed_at >= v_start::timestamp at time zone v_tz and t.completed_at < (v_end + 1)::timestamp at time zone v_tz
    ), worked as (
      select f.task_id, sum(f.worked_sec) / 60 as min from public.focus_sessions f
       where f.user_id = p_actor and f.ended_at is not null and f.task_id is not null group by f.task_id)
    select jsonb_build_object(
      'start', v_start, 'end', v_end,
      'days', (select jsonb_agg(jsonb_build_object(
                 'day', d::date, 'name', app.fmt_day(d::date), 'confirmation', app.confirmation(p_actor, d::date),
                 'chosen', (select coalesce(jsonb_agg(jsonb_build_object('id', p.id, 'title', p.title, 'done', p.done, 'done_on', p.done_on, 'now_on', p.now_on) order by p.done desc, p.title), '[]')
                              from picks p where p.day = d::date),
                 'done_count', (select count(*) from done where done.day = d::date)) order by d)
                 from generate_series(v_start, v_end, interval '1 day') d),
      -- One task chosen on two days is one task.
      'chosen_count', (select count(distinct id) from picks),
      'chosen_done_count', (select count(distinct id) from picks where done),
      'finished', (select coalesce(jsonb_agg(jsonb_build_object('id', x.id, 'title', x.title, 'area', a.name, 'day', x.day, 'focus_min', coalesce(w.min, 0)) order by x.completed_at desc), '[]')
                     from (select * from done order by completed_at desc limit 50) x
                     left join public.areas a on a.id = x.area_id left join worked w on w.task_id = x.id),
      'finished_count', (select count(*) from done),
      'stuck', app.stuck(p_actor, 10),
      'focus_min', app.focus_seconds(p_actor, v_start, v_end) / 60,
      -- Out of the days above, that end today: without this it looks as if tomorrow had no plan.
      'tomorrow_confirmation', app.confirmation(p_actor, v_today + 1),
      'context', app.context_of(p_actor)));
end $$;

-- The same as before, plus 'now', 'review' and 'focus_now'; and the summary brings the context.
create or replace function app.run(p_actor uuid, p_op text, p_args jsonb)
returns jsonb language plpgsql volatile set search_path = pg_catalog, public, app as $$
declare
  v_args jsonb := coalesce(p_args, '{}');
  v_write boolean := p_op in ('capture', 'organize', 'complete', 'plan_day', 'invite', 'accept_invite', 'leave_duo', 'save_profile', 'focus', 'save_area', 'focus_now');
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
        when 'summary'    then app.op_summary(p_actor, v_args) || jsonb_build_object('streak', app.op_streak(p_actor, v_args), 'context', app.context_of(p_actor))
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
        when 'now'        then app.op_now(p_actor)
        when 'review'     then app.op_review(p_actor, v_args)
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
      when 'focus_now' then app.op_focus_now(p_actor, v_args)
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
