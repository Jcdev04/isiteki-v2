-- Spec 09: focus sessions, one open at a time, seen by every device of the
-- person; and the antivision, in their own words. Nothing that exists changes.

alter table public.profiles add column antivision text not null default '' check (char_length(antivision) <= 240);

-- What a device says of a session: which part it is in and when that part
-- ends. The time is counted from the clock, so any device can show it.
create table public.focus_sessions (
  id          uuid primary key,
  user_id     uuid not null references public.profiles (id) on delete cascade,
  task_id     uuid references public.tasks (id) on delete set null,
  started_at  timestamptz not null,
  phase       text not null check (phase in ('work', 'rest', 'ready')),
  round       smallint not null check (round between 1 and 100),
  phase_min   smallint not null check (phase_min between 1 and 180),
  work_min    smallint not null check (work_min between 1 and 180),
  rest_min    smallint not null check (rest_min between 1 and 60),
  ends_at     timestamptz,
  left_sec    int check (left_sec between 0 and 10800),
  worked_sec  int not null check (worked_sec between 0 and 86400),
  revision    int not null check (revision >= 0),
  ended_at    timestamptz,
  updated_at  timestamptz not null default now(),
  -- Running has an end and paused has what is left. Waiting ("ready") keeps here when it began to wait.
  check ((ends_at is null) <> (left_sec is null))
);
create unique index focus_one_open on public.focus_sessions (user_id) where ended_at is null;
create index focus_by_person on public.focus_sessions (user_id, started_at);
alter table public.focus_sessions enable row level security;
revoke all on public.focus_sessions from anon, authenticated;

create or replace function app.now_of(p_actor uuid)
returns timestamptz language sql stable set search_path = pg_catalog, public, app as $$
  select app.local_now(p_actor) at time zone (select timezone from public.profiles where id = p_actor)
$$;

-- Seconds really worked: the parts already finished and what ran of this one. Pauses and rests do not count.
create or replace function app.focus_worked(f public.focus_sessions, p_now timestamptz)
returns int language sql immutable set search_path = pg_catalog, public, app as $$
  select f.worked_sec + case when f.phase = 'work' and f.ended_at is null then
    greatest(0, least(f.phase_min * 60, f.phase_min * 60 - coalesce(f.left_sec, ceil(extract(epoch from f.ends_at - p_now))::int))) else 0 end
$$;

create or replace function app.focus_seconds(p_actor uuid, p_from date, p_to date)
returns int language sql stable set search_path = pg_catalog, public, app as $$
  select coalesce(sum(app.focus_worked(f, app.now_of(p_actor))), 0)::int
    from public.focus_sessions f join public.profiles p on p.id = f.user_id
   where f.user_id = p_actor and (f.started_at at time zone p.timezone)::date between p_from and p_to
$$;

create or replace function app.focus_current(p_actor uuid)
returns jsonb language sql stable set search_path = pg_catalog, public, app as $$
  select to_jsonb(f) - 'user_id' - 'updated_at' - 'ended_at'
         || jsonb_build_object('title', coalesce(t.title, 'Enfoque'),
              'started_at', (extract(epoch from f.started_at) * 1000)::bigint, 'ends_at', (extract(epoch from f.ends_at) * 1000)::bigint)
    from public.focus_sessions f left join public.tasks t on t.id = f.task_id
   where f.user_id = p_actor and f.ended_at is null
$$;

-- The whole state of a session, as a device has it. The highest revision
-- stays: an old one that arrives late changes nothing. Times in milliseconds.
create or replace function app.op_focus(p_actor uuid, p_args jsonb)
returns jsonb language plpgsql volatile set search_path = pg_catalog, public, app as $$
declare
  v public.focus_sessions;
  v_old public.focus_sessions;
  v_now timestamptz := app.now_of(p_actor);
begin
  if p_args ->> 'id' is null or p_args ->> 'started_at' is null or p_args ->> 'revision' is null then
    perform app.reject('INVALID_INPUT', 'Faltan datos del enfoque.');
  end if;
  v.id := (p_args ->> 'id')::uuid;
  v.user_id := p_actor;
  select id into v.task_id from public.tasks where id = (p_args ->> 'task_id')::uuid and user_id = p_actor;
  v.started_at := to_timestamp((p_args ->> 'started_at')::bigint / 1000.0);
  v.phase := p_args ->> 'phase';
  v.round := (p_args ->> 'round')::smallint;
  v.phase_min := (p_args ->> 'phase_min')::smallint;
  v.work_min := (p_args ->> 'work_min')::smallint;
  v.rest_min := (p_args ->> 'rest_min')::smallint;
  v.ends_at := to_timestamp((p_args ->> 'ends_at')::bigint / 1000.0);
  v.left_sec := (p_args ->> 'left_sec')::int;
  v.worked_sec := (p_args ->> 'worked_sec')::int;
  v.revision := (p_args ->> 'revision')::int;
  v.updated_at := v_now;
  if coalesce((p_args ->> 'ended')::boolean, false) then v.ended_at := v_now; end if;
  if v.started_at > v_now + interval '1 day' or v.started_at < v_now - interval '30 days' then
    perform app.reject('INVALID_INPUT', 'La fecha del enfoque no es válida.');
  end if;

  select * into v_old from public.focus_sessions where id = v.id;
  if found then
    if v_old.user_id <> p_actor then perform app.reject('INVALID_INPUT', 'Ese enfoque no existe.'); end if;
    if v_old.ended_at is null and v.revision > v_old.revision then
      update public.focus_sessions set (phase, round, phase_min, ends_at, left_sec, worked_sec, revision, ended_at, updated_at)
        = (v.phase, v.round, v.phase_min, v.ends_at, v.left_sec, v.worked_sec, v.revision, v.ended_at, v.updated_at) where id = v.id;
    end if;
  else
    -- One at a time: the one that started last stays open.
    if v.ended_at is null and exists (select 1 from public.focus_sessions where user_id = p_actor and ended_at is null and started_at > v.started_at) then
      v.worked_sec := app.focus_worked(v, v_now); v.ended_at := v_now;
    end if;
    if v.ended_at is null then
      update public.focus_sessions f set worked_sec = app.focus_worked(f, v_now), ended_at = v_now, updated_at = v_now
       where user_id = p_actor and ended_at is null;
    end if;
    insert into public.focus_sessions values (v.*);
  end if;
  return jsonb_build_object('ok', true, 'code', 'FOCUS_SAVED', 'message', 'Enfoque guardado.', 'changed', '[]'::jsonb, 'warnings', '[]'::jsonb,
    'current', app.focus_current(p_actor));
end $$;

create or replace function app.op_profile(p_actor uuid, p_args jsonb)
returns jsonb language sql stable set search_path = pg_catalog, public as $$
  select jsonb_build_object('profile', jsonb_build_object('name', p.name, 'timezone', p.timezone, 'antivision', p.antivision))
    from public.profiles p where p.id = p_actor
$$;

-- The name, the antivision, or both: only what comes.
create or replace function app.op_save_profile(p_actor uuid, p_args jsonb)
returns jsonb language plpgsql volatile set search_path = pg_catalog, public, app as $$
declare
  v_name text := btrim(coalesce(p_args ->> 'name', ''));
  v_anti text := btrim(p_args ->> 'antivision');
begin
  if (p_args ? 'name' or v_anti is null) and char_length(v_name) not between 1 and 80 then
    perform app.reject('INVALID_INPUT', 'El nombre va de 1 a 80 caracteres.');
  end if;
  if char_length(v_anti) > 240 then
    perform app.reject('INVALID_INPUT', 'Tu antivisión va hasta 240 caracteres.');
  end if;
  update public.profiles set name = case when p_args ? 'name' then v_name else name end, antivision = coalesce(v_anti, antivision) where id = p_actor;
  return jsonb_build_object('ok', true, 'code', 'PROFILE_SAVED', 'changed', '[]'::jsonb, 'warnings', '[]'::jsonb,
    'message', case when p_args ? 'name' then format('Tu nombre quedó como %s.', v_name) else 'Guardado.' end) || app.op_profile(p_actor, '{}');
end $$;

-- The same as before, with the time in focus.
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
      'focus_sec', app.focus_seconds(p_actor, v_start, v_start + 6),
      'done_by_area', (select coalesce(jsonb_agg(jsonb_build_object('area_id', x.area_id, 'area', a.name, 'count', x.n)
                                                 order by x.n desc, a.name nulls last), '[]')
                         from (select area_id, count(*) as n from done group by area_id) x
                         left join public.areas a on a.id = x.area_id)));
end $$;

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
                                'today_sec', app.focus_seconds(p_actor, app.local_now(p_actor)::date, app.local_now(p_actor)::date)),
    'week', app.op_week(p_actor, '{}'))
$$;

-- The same as before, plus the write 'focus'.
create or replace function app.run(p_actor uuid, p_op text, p_args jsonb)
returns jsonb language plpgsql volatile set search_path = pg_catalog, public, app as $$
declare
  v_args jsonb := coalesce(p_args, '{}');
  v_write boolean := p_op in ('capture', 'organize', 'complete', 'plan_day', 'invite', 'accept_invite', 'leave_duo', 'save_profile', 'focus');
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
