-- LOCAL ONLY. Runs on `supabase db reset` against the Docker base; it is
-- never applied to a cloud project. Two fictitious people to open the app
-- in the emulator without Google. The password is not a secret: these
-- accounts exist only on the developer's own machine.
--   jesus@isiteki.local / isiteki-local   (Trabajo, Tindivo, Finanzas, Personal)
--   julio@isiteki.local / isiteki-local   (Trabajo, Personal)
insert into auth.users (instance_id, id, aud, role, email, encrypted_password, email_confirmed_at,
                        raw_app_meta_data, raw_user_meta_data, created_at, updated_at,
                        confirmation_token, email_change, email_change_token_new, recovery_token)
values
  ('00000000-0000-0000-0000-000000000000', '11111111-1111-4111-8111-111111111111', 'authenticated', 'authenticated',
   'jesus@isiteki.local', extensions.crypt('isiteki-local', extensions.gen_salt('bf')), now(),
   '{"provider":"email","providers":["email"],"areas":[
      {"name":"Trabajo","color":"blue","icon":"briefcase","is_work":true},
      {"name":"Tindivo","color":"orange","icon":"rocket"},
      {"name":"Finanzas","color":"green","icon":"coin"},
      {"name":"Personal","color":"purple","icon":"heart"}]}',
   '{"name":"Jesús"}', now(), now(), '', '', '', ''),
  ('00000000-0000-0000-0000-000000000000', '22222222-2222-4222-8222-222222222222', 'authenticated', 'authenticated',
   'julio@isiteki.local', extensions.crypt('isiteki-local', extensions.gen_salt('bf')), now(),
   '{"provider":"email","providers":["email"]}', '{"name":"Julio"}', now(), now(), '', '', '', '');

insert into auth.identities (id, user_id, provider_id, identity_data, provider, last_sign_in_at, created_at, updated_at)
select gen_random_uuid(), u.id, u.id::text, jsonb_build_object('sub', u.id::text, 'email', u.email),
       'email', now(), now(), now()
  from auth.users u where u.email like '%@isiteki.local';
