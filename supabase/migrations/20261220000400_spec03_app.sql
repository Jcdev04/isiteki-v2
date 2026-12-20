-- Spec 03 · What the app needs from the service beyond specs 01 and 02.

-- Change the name shown to the partner and in Perfil.
create or replace function app.op_save_profile(p_actor uuid, p_args jsonb)
returns jsonb language plpgsql volatile set search_path = pg_catalog, public, app as $$
declare
  v_name text := btrim(coalesce(p_args ->> 'name', ''));
begin
  if char_length(v_name) not between 1 and 80 then
    perform app.reject('INVALID_INPUT', 'El nombre va de 1 a 80 caracteres.');
  end if;
  update public.profiles set name = v_name where id = p_actor;
  return jsonb_build_object('ok', true, 'code', 'PROFILE_SAVED', 'changed', '[]'::jsonb, 'warnings', '[]'::jsonb,
    'message', format('Tu nombre quedó como %s.', v_name),
    'profile', jsonb_build_object('name', v_name));
end $$;

-- "Crear mi clave" in Perfil: a new connector key for the signed-in person.
-- Shown once; the previous one stops working. Only the app can call it
-- (never the connector: a key cannot make another key).
create or replace function public.isiteki_new_key()
returns text language plpgsql volatile security definer set search_path = pg_catalog, public, app as $$
begin
  if auth.uid() is null then
    raise exception 'not signed in' using errcode = '28000';
  end if;
  perform app.revoke_keys(auth.uid());
  return app.issue_key(auth.uid());
end $$;

revoke all on all functions in schema app from public, anon, authenticated, service_role;
revoke all on function public.isiteki_new_key() from public, anon, service_role;
grant execute on function public.isiteki_new_key() to authenticated;
