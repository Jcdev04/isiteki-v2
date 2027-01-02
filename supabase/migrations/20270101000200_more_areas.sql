-- Spec 22: as many areas as the person wants, with four more colors and twelve more icons.
-- The app suggests 6 to 10 and forbids none; 30 only keeps a mistake from filling the list.
alter table public.areas
  drop constraint areas_color_check, drop constraint areas_icon_check, drop constraint areas_position_check,
  add constraint areas_color_check check (color in ('blue', 'orange', 'green', 'purple', 'pink', 'teal', 'sky', 'lime', 'brown', 'fuchsia')),
  add constraint areas_icon_check check (icon in ('briefcase', 'rocket', 'coin', 'heart', 'home', 'book', 'cap', 'growth', 'pulse', 'bulb', 'palette', 'music', 'people', 'star', 'plane', 'code', 'dumbbell', 'robot')),
  add constraint areas_position_check check (position between 1 and 30);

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
    if coalesce(p_args ->> 'color', a.color, '') <> all (array['blue', 'orange', 'green', 'purple', 'pink', 'teal', 'sky', 'lime', 'brown', 'fuchsia'])
       or coalesce(p_args ->> 'icon', a.icon, '') <> all (array['briefcase', 'rocket', 'coin', 'heart', 'home', 'book', 'cap', 'growth', 'pulse', 'bulb', 'palette', 'music', 'people', 'star', 'plane', 'code', 'dumbbell', 'robot']) then
      perform app.reject('INVALID_INPUT', 'Ese color o ese ícono no está entre los que hay.');
    end if;
    if v_id is null then
      if (select count(*) from public.areas where user_id = p_actor) >= 30 then
        perform app.reject('INVALID_INPUT', 'Ya tienes 30 áreas y no caben más. Cambia o elimina una.');
      end if;
      insert into public.areas (user_id, name, color, icon, position)
      values (p_actor, v_name, p_args ->> 'color', p_args ->> 'icon',
              (select min(n) from generate_series(1, 30) n where n not in (select x.position from public.areas x where x.user_id = p_actor)));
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

revoke all on all functions in schema app from public, anon, authenticated, service_role;
