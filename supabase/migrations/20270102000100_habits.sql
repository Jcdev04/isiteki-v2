-- Spec 23: habits. Three new tables and three operations; nothing that exists changes, only `home` says more.

-- Who a habit is. Its name, icon and color are one, everywhere and always.
create table public.habits (
  id          uuid primary key default gen_random_uuid(),
  user_id     uuid not null references public.profiles (id) on delete cascade,
  name        text not null check (char_length(btrim(name)) between 1 and 20),
  icon        text not null check (char_length(icon) between 1 and 32),   -- a name the app knows, or one emoji
  color       text not null check (color in ('blue', 'orange', 'green', 'purple', 'pink', 'teal', 'sky', 'lime', 'brown', 'fuchsia')),
  -- "plan" is never marked by hand: it is done when tomorrow was confirmed in time.
  kind        text not null default 'normal' check (kind in ('normal', 'plan')),
  remind      text not null default 'none' check (remind in ('none', 'soft', 'alarm')),
  remind_at   time(0),
  created_at  timestamptz not null default clock_timestamp(),   -- their order
  unique (user_id, id),
  check (remind = 'none' or remind_at is not null)
);
create unique index habits_one_plan on public.habits (user_id) where kind = 'plan';

-- What it asks for, from which day on. Changing, archiving and bringing back are new rows: the past is never touched.
create table public.habit_versions (
  user_id     uuid not null,
  habit_id    uuid not null,
  from_day    date not null,
  goal        text not null check (char_length(btrim(goal)) between 1 and 80),
  minimum       text not null default '' check (char_length(minimum) <= 80),
  days        smallint[] not null check (cardinality(days) between 1 and 7 and days <@ array[1, 2, 3, 4, 5, 6, 7]::smallint[]),
  active      boolean not null default true,
  primary key (habit_id, from_day),
  foreign key (user_id, habit_id) references public.habits (user_id, id) on delete cascade
);

-- One mark for each habit and day: whole or a part.
create table public.habit_marks (
  user_id     uuid not null,
  habit_id    uuid not null,
  day         date not null,
  whole       boolean not null,
  marked_at   timestamptz not null default now(),
  primary key (habit_id, day),
  foreign key (user_id, habit_id) references public.habits (user_id, id) on delete cascade
);

alter table public.habits enable row level security;
alter table public.habit_versions enable row level security;
alter table public.habit_marks enable row level security;
revoke all on public.habits, public.habit_versions, public.habit_marks from anon, authenticated;

-- What was to be done each day, as it was then, and how it went. mark: "full", "half" or null.
create or replace function app.habits_on(p_actor uuid, p_from date, p_to date)
returns table (day date, id uuid, name text, icon text, color text, kind text, goal text, minimum text, mark text, created_at timestamptz)
language sql stable set search_path = pg_catalog, public, app as $$
  select d::date, h.id, h.name, h.icon, h.color, h.kind, v.goal, v.minimum,
         case when h.kind = 'plan' then case when app.fulfilled_at(p_actor, d::date + 1) is not null then 'full' end
              when m.whole then 'full' when not m.whole then 'half' end,
         h.created_at
    from generate_series(p_from::timestamp, p_to::timestamp, interval '1 day') d
    join public.habits h on h.user_id = p_actor
    cross join lateral (select x.* from public.habit_versions x where x.habit_id = h.id and x.from_day <= d::date order by x.from_day desc limit 1) v
    left join public.habit_marks m on m.habit_id = h.id and m.day = d::date
   where v.active and extract(isodow from d)::smallint = any(v.days)
$$;

-- One day, habit by habit, in the order they were made.
create or replace function app.habits_day(p_actor uuid, p_day date)
returns jsonb language sql stable set search_path = pg_catalog, public, app as $$
  select coalesce(jsonb_agg(jsonb_build_object('id', h.id, 'name', h.name, 'icon', h.icon, 'color', h.color, 'kind', h.kind,
                                               'goal', h.goal, 'minimum', h.minimum, 'mark', h.mark) order by h.created_at, h.id), '[]')
    from app.habits_on(p_actor, p_day, p_day) h
$$;

-- The thirty days up to one. A day with nothing to do is not here.
create or replace function app.habits_days(p_actor uuid, p_to date)
returns jsonb language sql stable set search_path = pg_catalog, public, app as $$
  select coalesce(jsonb_agg(jsonb_build_object('day', x.day, 'of', x.n, 'full', x.f, 'half', x.h, 'pct', round(100 * (x.f + 0.5 * x.h) / x.n)) order by x.day), '[]')
    from (select h.day, count(*) n, count(*) filter (where h.mark = 'full') f, count(*) filter (where h.mark = 'half') h
            from app.habits_on(p_actor, p_to - 29, p_to) h group by h.day) x
$$;

-- Everything the app shows at once. "all": each one as it will be from now on; "starts": if its last change is for tomorrow.
create or replace function app.habits_now(p_actor uuid)
returns jsonb language sql stable set search_path = pg_catalog, public, app as $$
  select jsonb_build_object(
    'today', app.habits_day(p_actor, n.today),
    'days', app.habits_days(p_actor, n.today),
    'first_day', (select min(v.from_day) from public.habit_versions v where v.user_id = p_actor),
    'all', (select coalesce(jsonb_agg(jsonb_build_object('id', h.id, 'name', h.name, 'icon', h.icon, 'color', h.color, 'kind', h.kind,
                     'goal', v.goal, 'minimum', v.minimum, 'days', to_jsonb(v.days), 'active', v.active, 'remind', h.remind, 'remind_at', left(h.remind_at::text, 5),
                     'starts', case when v.from_day > n.today then v.from_day end) order by h.created_at, h.id), '[]')
              from public.habits h
              cross join lateral (select x.* from public.habit_versions x where x.habit_id = h.id order by x.from_day desc limit 1) v
             where h.user_id = p_actor))
    from (select app.local_now(p_actor)::date as today) n
$$;

-- How they are after writing one: always of now, also when an old request is answered again.
create or replace function app.habits_after(p_actor uuid, p_op text)
returns jsonb language sql stable set search_path = pg_catalog, public, app as $$
  select case when p_op in ('save_habit', 'mark_habit') then jsonb_build_object('habits', app.habits_now(p_actor)) else '{}' end
$$;

-- "day": that day, habit by habit. "to": the thirty days that end there. Without them, today.
create or replace function app.op_habits(p_actor uuid, p_args jsonb)
returns jsonb language plpgsql stable set search_path = pg_catalog, public, app as $$
declare
  v_today date := app.local_now(p_actor)::date;
  v_day date := coalesce(app.parse_date(p_args -> 'day', 'day'), v_today);
  v_to date := least(coalesce(app.parse_date(p_args -> 'to', 'to'), v_today), v_today);
  v_days jsonb := app.habits_days(p_actor, v_to);
begin
  if v_day > v_today then
    perform app.reject('INVALID_INPUT', 'Ese día todavía no llega.');
  end if;
  return jsonb_build_object('habits', app.habits_now(p_actor) - 'days', 'day', v_day, 'of_day', app.habits_day(p_actor, v_day), 'to', v_to, 'days', v_days,
    -- Of the days that are over: what Claude says, without counting by itself.
    'average_7', (select round(100 * avg(((d ->> 'full')::numeric + 0.5 * (d ->> 'half')::numeric) / (d ->> 'of')::numeric)) from jsonb_array_elements(v_days) d where (d ->> 'day')::date between v_to - 6 and v_today - 1),
    'average_30', (select round(100 * avg(((d ->> 'full')::numeric + 0.5 * (d ->> 'half')::numeric) / (d ->> 'of')::numeric)) from jsonb_array_elements(v_days) d where (d ->> 'day')::date < v_today));
end $$;

create or replace function app.op_save_habit(p_actor uuid, p_args jsonb)
returns jsonb language plpgsql volatile set search_path = pg_catalog, public, app as $$
declare
  v_today date := app.local_now(p_actor)::date;
  v_id uuid := (p_args ->> 'id')::uuid;
  v_new boolean := v_id is null;
  v_name text := btrim(p_args ->> 'name');
  v_days smallint[];
  v_from date := v_today;
  v_said text;
  h public.habits;
  o public.habit_versions;   -- as it is
  n public.habit_versions;   -- as it will be
begin
  if v_new then
    if (select count(*) from public.habits where user_id = p_actor) >= 60 then
      perform app.reject('INVALID_INPUT', 'Ya tienes 60 hábitos, contando los archivados. Recupera o cambia uno.');
    end if;
    h.kind := coalesce(p_args ->> 'kind', 'normal');
    n.minimum := ''; n.days := '{1,2,3,4,5,6,7}'; n.active := true;
  else
    select * into h from public.habits where id = v_id and user_id = p_actor;
    if not found then
      perform app.reject('NOT_FOUND', 'Ese hábito ya no está.');
    end if;
    select * into o from public.habit_versions where habit_id = v_id order by from_day desc limit 1;
    n := o;
  end if;

  if v_new or p_args ? 'name' then
    if char_length(coalesce(v_name, '')) not between 1 and 20 then
      perform app.reject('INVALID_INPUT', 'El nombre de un hábito va de 1 a 20 letras.');
    end if;
    h.name := v_name;
  end if;
  n.goal := btrim(coalesce(p_args ->> 'goal', n.goal));
  if char_length(coalesce(n.goal, '')) not between 1 and 80 then
    perform app.reject('INVALID_INPUT', 'Falta decir cuándo está completo, en 80 letras o menos.');
  end if;
  n.minimum := btrim(coalesce(p_args ->> 'minimum', n.minimum));
  if char_length(n.minimum) > 80 then
    perform app.reject('INVALID_INPUT', 'La versión mínima va en 80 letras o menos.');
  end if;
  if p_args ? 'days' then
    select array_agg(distinct x::smallint order by x::smallint) into v_days from jsonb_array_elements_text(p_args -> 'days') x;
    if v_days is null or not v_days <@ array[1, 2, 3, 4, 5, 6, 7]::smallint[] then
      perform app.reject('INVALID_INPUT', 'Elige al menos un día de la semana.');
    end if;
    n.days := v_days;
  end if;
  n.active := not coalesce((p_args ->> 'archived')::boolean, not n.active);
  h.icon := btrim(coalesce(p_args ->> 'icon', h.icon, 'star'));
  h.color := coalesce(p_args ->> 'color', h.color, 'blue');
  h.remind := coalesce(p_args ->> 'remind', h.remind, 'none');
  h.remind_at := coalesce((p_args ->> 'remind_at')::time, h.remind_at);
  if h.remind <> 'none' and h.remind_at is null then
    perform app.reject('INVALID_INPUT', 'Falta la hora del aviso.');
  end if;
  if h.kind = 'plan' and h.remind <> 'none' then
    perform app.reject('INVALID_INPUT', 'Para planear mañana ya tienes sus propios avisos, en Perfil.');
  end if;
  if v_new and h.kind = 'plan' and exists (select 1 from public.habits where user_id = p_actor and kind = 'plan') then
    perform app.reject('INVALID_INPUT', 'Ese hábito ya lo tienes. Si está archivado, recupéralo.');
  end if;
  if n.active and exists (
       select 1 from public.habits x
        cross join lateral (select y.active from public.habit_versions y where y.habit_id = x.id order by y.from_day desc limit 1) y
        where x.user_id = p_actor and x.id is distinct from v_id and y.active and lower(btrim(x.name)) = lower(h.name)) then
    perform app.reject('INVALID_INPUT', format('Ya tienes un hábito llamado "%s".', h.name));
  end if;

  if v_new then
    insert into public.habits (user_id, name, icon, color, kind, remind, remind_at)
    values (p_actor, h.name, h.icon, h.color, h.kind, h.remind, h.remind_at) returning * into h;
  else
    update public.habits set name = h.name, icon = h.icon, color = h.color, remind = h.remind, remind_at = h.remind_at where id = v_id;
  end if;

  if v_new or (n.goal, n.minimum, n.days, n.active) is distinct from (o.goal, o.minimum, o.days, o.active) then
    -- Marked today: today stays as it was done, and this is for tomorrow.
    if exists (select 1 from app.habits_on(p_actor, v_today, v_today) x where x.id = h.id and x.mark is not null) then
      v_from := v_today + 1;
    end if;
    delete from public.habit_versions where habit_id = h.id and from_day >= v_from;
    insert into public.habit_versions (user_id, habit_id, from_day, goal, minimum, days, active)
    values (p_actor, h.id, v_from, n.goal, n.minimum, n.days, n.active);
  end if;

  v_said := case when v_new then format('Hábito creado: %s.', h.name)
                 when o.active and not n.active then format('Archivado: %s. Lo que marcaste se conserva.', h.name)
                 when not o.active and n.active then format('Recuperado: %s.', h.name)
                 else 'Hábito guardado.' end
         || case when v_from > v_today then ' Vale desde mañana, porque hoy ya está marcado.' else '' end;
  return jsonb_build_object('ok', true, 'code', 'HABIT_SAVED', 'message', v_said, 'id', h.id, 'changed', '[]'::jsonb, 'warnings', '[]'::jsonb);
end $$;

-- mark: "full", "half" or "none". The day is the one of the person when they touched it: without connection it may arrive days later.
-- "recent": only today and yesterday. It is what Claude may mark.
create or replace function app.op_mark_habit(p_actor uuid, p_args jsonb)
returns jsonb language plpgsql volatile set search_path = pg_catalog, public, app as $$
declare
  v_today date := app.local_now(p_actor)::date;
  v_day date := coalesce(app.parse_date(p_args -> 'day', 'day'), v_today);
  v_mark text := coalesce(p_args ->> 'mark', '');
  v_id uuid := (p_args ->> 'id')::uuid;
  h public.habits;
begin
  select * into h from public.habits where id = v_id and user_id = p_actor;
  if not found then
    perform app.reject('NOT_FOUND', 'Ese hábito ya no está.');
  end if;
  if h.kind = 'plan' then
    perform app.reject('INVALID_INPUT', 'Este se marca solo, cuando dejas listo mañana.');
  end if;
  if v_mark not in ('full', 'half', 'none') then
    perform app.reject('INVALID_INPUT', 'Falta decir cómo fue: full, half o none.');
  end if;
  if v_day > v_today or v_day < v_today - (case when (p_args ->> 'recent')::boolean then 1 else 7 end) then
    perform app.reject('INVALID_INPUT', 'Ese día ya no se puede marcar.');
  end if;
  if not exists (select 1 from app.habits_on(p_actor, v_day, v_day) x where x.id = v_id) then
    perform app.reject('INVALID_INPUT', format('"%s" no toca ese día.', h.name));
  end if;
  if v_mark = 'none' then
    delete from public.habit_marks where habit_id = v_id and day = v_day;
  else
    insert into public.habit_marks (user_id, habit_id, day, whole) values (p_actor, v_id, v_day, v_mark = 'full')
      on conflict (habit_id, day) do update set whole = excluded.whole, marked_at = now();
  end if;
  return jsonb_build_object('ok', true, 'code', 'HABIT_MARKED',
    'message', case v_mark when 'full' then format('Completo: %s.', h.name) when 'half' then format('Una parte: %s.', h.name) else format('Sin marcar: %s.', h.name) end,
    'changed', '[]'::jsonb, 'warnings', '[]'::jsonb);
end $$;

-- As in part 3 of spec 11, and with the habits.
create or replace function app.op_home(p_actor uuid)
returns jsonb language sql stable set search_path = pg_catalog, public, app as $$
  select jsonb_build_object(
    'summary', app.op_summary(p_actor, '{}') || jsonb_build_object('streak', app.op_streak(p_actor, '{}')),
    -- Every pending task, wherever it is, and what was already done of today.
    'tasks', (select coalesce(jsonb_agg(app.task_json(t) order by t.created_at, t.id), '[]')
                from public.tasks t
               where t.user_id = p_actor and t.deleted_at is null
                 and (t.completed_at is null or (t.place = 'day' and t.day = (select app.local_now(p_actor)::date)))),
    'areas', app.op_areas(p_actor, '{}') -> 'areas',
    'profile', (app.op_profile(p_actor, '{}') -> 'profile') - 'context',
    'alarms', app.op_alarms(p_actor) -> 'items',
    'focus', jsonb_build_object('current', app.focus_current(p_actor),
                                'today_sec', app.focus_seconds(p_actor, app.local_now(p_actor)::date, app.local_now(p_actor)::date),
                                'by_task', app.focus_by_task(p_actor)),
    'week', app.op_week(p_actor, '{}'),
    'habits', app.habits_now(p_actor))
$$;

-- The same as before, with the three new operations.
create or replace function app.run(p_actor uuid, p_op text, p_args jsonb)
returns jsonb language plpgsql volatile set search_path = pg_catalog, public, app as $$
declare
  v_args jsonb := coalesce(p_args, '{}');
  v_write boolean := p_op in ('capture', 'organize', 'complete', 'plan_day', 'invite', 'accept_invite', 'leave_duo', 'save_profile', 'focus', 'save_area', 'focus_now', 'save_habit', 'mark_habit');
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
        when 'habits'     then app.op_habits(p_actor, v_args)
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
      return app.live(p_actor, p_op, v_args, v_prev.response) || app.habits_after(p_actor, p_op) || jsonb_build_object('replayed', true) || app.dates(p_actor);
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
      when 'save_habit' then app.op_save_habit(p_actor, v_args)
      when 'mark_habit' then app.op_mark_habit(p_actor, v_args)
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

  return app.live(p_actor, p_op, v_args, v_response) || case when (v_response ->> 'ok')::boolean then app.habits_after(p_actor, p_op) else '{}' end || app.dates(p_actor);
end $$;

revoke all on all functions in schema app from public, anon, authenticated, service_role;
