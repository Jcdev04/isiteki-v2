-- "Historial" of several days in one question (spec 19). The same as before, and with "finished":
-- "days" brings also the days before that one (1 to 31; without it, only that day), and each task
-- says the day and the hour it was finished, by the clock of the person.
create or replace function app.op_day(p_actor uuid, p_args jsonb)
returns jsonb language plpgsql stable set search_path = pg_catalog, public, app as $$
declare
  v_day date := app.parse_date(p_args -> 'day', 'day');
  v_tz text := (select timezone from public.profiles where id = p_actor);
  v_duration int;
  v_days int := least(greatest(coalesce((p_args ->> 'days')::int, 1), 1), 31);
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
    'free_slots', case when v_duration is not null then app.free_slots(p_actor, v_day, v_duration) end)
    || case when p_args -> 'finished' = 'true'::jsonb then jsonb_build_object('finished', (
         select coalesce(jsonb_agg(app.task_json(t) || jsonb_build_object(
                  'done_on', (t.completed_at at time zone v_tz)::date,
                  'done_at', to_char(t.completed_at at time zone v_tz, 'HH24:MI')) order by t.completed_at desc, t.id), '[]')
           from public.tasks t
          where t.user_id = p_actor and t.deleted_at is null
            and t.completed_at >= (v_day - v_days + 1)::timestamp at time zone v_tz
            and t.completed_at < (v_day + 1)::timestamp at time zone v_tz)) else '{}'::jsonb end;
end $$;
