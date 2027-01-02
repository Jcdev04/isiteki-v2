-- A task that crosses several was said with the first one only: the person
-- fixed that one and found the next. Now they are all named at once: up to
-- three with their hours, and how many more there are.
create or replace function app.overlaps(p_actor uuid, p_task uuid)
returns setof public.tasks language sql stable set search_path = pg_catalog, public as $$
  select o.* from public.tasks o join public.tasks t on t.id = p_task
   where o.user_id = p_actor and o.id <> t.id and t.user_id = p_actor
     and o.place = 'day' and o.day = t.day
     and o.start_time is not null and o.completed_at is null and o.deleted_at is null
     and t.start_time is not null and t.completed_at is null and t.deleted_at is null
     and tsrange(o.day + o.start_time, o.day + o.start_time + make_interval(mins => o.duration_min::int), '[)')
      && tsrange(t.day + t.start_time, t.day + t.start_time + make_interval(mins => t.duration_min::int), '[)')
   order by o.start_time, o.id
$$;

create or replace function app.overlap_warnings(p_actor uuid, p_ids uuid[])
returns jsonb language plpgsql stable set search_path = pg_catalog, public, app as $$
declare
  v_id uuid;
  v_title text;
  o public.tasks;
  v_said text[] := '{}';
  v_pair text;
  v_with text[];
  v_n int;
  v_out jsonb := '[]';
begin
  for v_id in select u from unnest(p_ids) with ordinality as x(u, k) group by u order by min(k) loop
    v_with := '{}';
    for o in select * from app.overlaps(p_actor, v_id) loop
      v_pair := least(v_id, o.id) || '/' || greatest(v_id, o.id);
      if v_pair = any (v_said) then continue; end if;   -- each pair once
      v_said := v_said || v_pair;
      v_with := v_with || format('"%s", de %s a %s', o.title,
        app.fmt_min(app.minutes(o.start_time)), app.fmt_min(app.minutes(o.start_time) + o.duration_min));
    end loop;
    v_n := cardinality(v_with);
    if v_n = 0 then continue; end if;
    select title into v_title from public.tasks where id = v_id;
    v_out := v_out || to_jsonb(format('Guardada. Ojo: "%s" se cruza con %s%s%s.', v_title,
      case when v_n > 1 then v_n || ' tareas: ' else '' end,
      array_to_string(v_with[1:3], '; '),
      case when v_n > 3 then format('; y %s más', v_n - 3) else '' end));
  end loop;
  return v_out;
end $$;

-- Nobody else asked for only the first one.
drop function if exists app.find_overlap(uuid, uuid);

revoke all on all functions in schema app from public, anon, authenticated, service_role;
