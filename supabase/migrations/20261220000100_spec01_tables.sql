-- Spec 01 · Tables, constraints, RLS and privileges.
-- Rules live in schema `app` (next migration). Nobody writes to these
-- tables directly: anon/authenticated can only read their own rows.

create extension if not exists btree_gist with schema extensions;
create extension if not exists pgcrypto with schema extensions;
create extension if not exists unaccent with schema extensions;

create schema if not exists app;
revoke all on schema app from public, anon, authenticated;

-- ---------------------------------------------------------------------------
-- profiles: one row per person. Its row is also the per-person write lock.
-- ---------------------------------------------------------------------------
create table public.profiles (
  id          uuid primary key references auth.users (id) on delete cascade,
  name        text not null default '' check (char_length(name) <= 80),
  timezone    text not null default 'America/Lima',
  context     text not null default '' check (char_length(context) <= 4000),
  created_at  timestamptz not null default now()
);

-- ---------------------------------------------------------------------------
-- areas: up to 6 per person, fixed palettes of colors and icons.
-- ---------------------------------------------------------------------------
create table public.areas (
  id          uuid primary key default gen_random_uuid(),
  user_id     uuid not null references public.profiles (id) on delete cascade,
  name        text not null check (char_length(btrim(name)) between 1 and 30),
  color       text not null check (color in ('blue','orange','green','purple','pink','teal')),
  icon        text not null check (icon in ('briefcase','rocket','coin','heart','home','book')),
  position    smallint not null check (position between 1 and 6),
  is_work     boolean not null default false,
  client_id   text,
  created_at  timestamptz not null default now(),
  unique (user_id, id)
);
create unique index areas_user_name_key on public.areas (user_id, lower(btrim(name)));
create unique index areas_user_client_key on public.areas (user_id, client_id) where client_id is not null;
create unique index areas_one_work on public.areas (user_id) where is_work;

-- ---------------------------------------------------------------------------
-- tasks
-- ---------------------------------------------------------------------------
create table public.tasks (
  id             uuid primary key default gen_random_uuid(),
  user_id        uuid not null references public.profiles (id) on delete cascade,
  title          text not null check (char_length(btrim(title)) between 1 and 200),
  area_id        uuid,
  place          text not null default 'inbox' check (place in ('inbox','day','later')),
  day            date,
  position       smallint check (position between 1 and 3),
  -- The position a task had when it was completed or deleted, so undo can
  -- put it back. Null means "was never chosen" at that moment.
  last_position  smallint check (last_position between 1 and 3),
  start_time     time(0),
  duration_min   smallint,
  rings          boolean,
  completed_at   timestamptz,
  deleted_at     timestamptz,
  client_id      text,
  created_at     timestamptz not null default clock_timestamp(),
  updated_at     timestamptz not null default clock_timestamp(),

  -- An area of someone else is impossible: the FK includes the owner.
  -- On area delete only area_id is cleared (PG15+ column list).
  foreign key (user_id, area_id) references public.areas (user_id, id)
    on delete set null (area_id),

  -- Valid combinations (03-arquitectura.md).
  constraint tasks_place_day check (
    (place = 'day') = (day is not null)
  ),
  constraint tasks_position_only_pending_day check (
    position is null or (place = 'day' and completed_at is null and deleted_at is null)
  ),
  constraint tasks_time_only_on_day check (
    start_time is null or place = 'day'
  ),
  constraint tasks_time_fields_together check (
    (start_time is null and duration_min is null and rings is null)
    or (start_time is not null and duration_min is not null and rings is not null)
  ),
  constraint tasks_duration_steps check (
    duration_min is null or (duration_min >= 30 and duration_min % 30 = 0)
  ),
  constraint tasks_minutes_only check (
    start_time is null or extract(second from start_time) = 0
  ),
  constraint tasks_ends_same_day check (
    start_time is null
    or extract(epoch from start_time) / 60 + duration_min <= 1440
  ),

  -- One thing at a time: two pending timed tasks never overlap. Deferred so
  -- one call can swap two times; functions force it before answering.
  constraint tasks_no_overlap exclude using gist (
    user_id with =,
    tsrange(day + start_time, day + start_time + make_interval(mins => duration_min), '[)') with &&
  ) where (place = 'day' and start_time is not null and completed_at is null and deleted_at is null)
    deferrable initially deferred,

  -- Never two chosen tasks with the same number on the same day. Deferred
  -- so positions can be renumbered inside one call.
  constraint tasks_unique_position exclude using gist (
    user_id with =, day with =, position with =
  ) where (position is not null)
    deferrable initially deferred
);
create unique index tasks_user_client_key on public.tasks (user_id, client_id) where client_id is not null;
create index tasks_user_place_day on public.tasks (user_id, place, day) where deleted_at is null;
create index tasks_user_updated on public.tasks (user_id, updated_at);

create or replace function app.touch_task() returns trigger
language plpgsql set search_path = pg_catalog as $$
begin
  if tg_op = 'UPDATE' and new is not distinct from old then
    return new;
  end if;
  new.updated_at := clock_timestamp();
  return new;
end $$;
create trigger tasks_touch before insert or update on public.tasks
  for each row execute function app.touch_task();

-- ---------------------------------------------------------------------------
-- day_plans: the FIRST valid confirmation per person and day. Never changes.
-- ---------------------------------------------------------------------------
create table public.day_plans (
  user_id       uuid not null references public.profiles (id) on delete cascade,
  day           date not null,
  confirmed_at  timestamptz not null,
  rest          boolean not null default false,
  primary key (user_id, day)
);

-- ---------------------------------------------------------------------------
-- mcp_tokens: only the SHA-256 fingerprint of each isk_ key.
-- ---------------------------------------------------------------------------
create table public.mcp_tokens (
  id          uuid primary key default gen_random_uuid(),
  user_id     uuid not null references public.profiles (id) on delete cascade,
  token_hash  bytea not null unique,
  created_at  timestamptz not null default now(),
  revoked_at  timestamptz
);

-- ---------------------------------------------------------------------------
-- requests: answered writes, so a retry returns the same answer.
-- ---------------------------------------------------------------------------
create table public.requests (
  user_id     uuid not null references public.profiles (id) on delete cascade,
  request_id  text not null check (char_length(request_id) between 1 and 100),
  op          text not null,
  args_hash   text not null,
  response    jsonb not null,
  created_at  timestamptz not null default now(),
  primary key (user_id, request_id)
);
create index requests_created on public.requests (user_id, created_at);

-- ---------------------------------------------------------------------------
-- RLS and privileges: read own rows only; no direct writes for anyone
-- outside the owner role. mcp_tokens and requests are not readable at all.
-- ---------------------------------------------------------------------------
alter table public.profiles   enable row level security;
alter table public.areas      enable row level security;
alter table public.tasks      enable row level security;
alter table public.day_plans  enable row level security;
alter table public.mcp_tokens enable row level security;
alter table public.requests   enable row level security;

revoke all on public.profiles, public.areas, public.tasks, public.day_plans,
              public.mcp_tokens, public.requests
  from anon, authenticated;
grant select on public.profiles, public.areas, public.tasks, public.day_plans
  to authenticated;

create policy profiles_read_own  on public.profiles  for select to authenticated using (id = (select auth.uid()));
create policy areas_read_own     on public.areas     for select to authenticated using (user_id = (select auth.uid()));
create policy tasks_read_own     on public.tasks     for select to authenticated using (user_id = (select auth.uid()) and deleted_at is null);
create policy day_plans_read_own on public.day_plans for select to authenticated using (user_id = (select auth.uid()));
