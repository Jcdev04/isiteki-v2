-- What the app adds: change the name, and make a connector key from Perfil.
begin;
\ir helpers/setup.psql
select * from no_plan();

select is((tests.w(tests.ana(), 'save_profile', '{"name":"  Ana María "}')) ->> 'code', 'PROFILE_SAVED', 'the name is saved');
select is((select name from public.profiles where id = tests.ana()), 'Ana María', 'trimmed');
select is((tests.w(tests.ana(), 'save_profile', '{"name":"  "}')) ->> 'code', 'INVALID_INPUT', 'an empty name is refused');

-- A key from the app: only for the signed-in person, and the old one stops working.
select throws_ok($$ select public.isiteki_new_key() $$, '28000', null, 'no key without a session');
set local role authenticated;
select set_config('request.jwt.claims', format('{"sub":"%s","role":"authenticated"}', tests.ana()), true);
create temp table k as select public.isiteki_new_key() as k1;
alter table k add k2 text;
update k set k2 = public.isiteki_new_key();
reset role;
select ok((select k1 ~ '^isk_[0-9a-f]{64}$' and k1 <> k2 from k), 'the key has the usual shape and each one is new');
select is((select app.key_owner(k2) from k), tests.ana(), 'the new key is hers');
select is((select app.key_owner(k1) from k), null, 'the previous key no longer works');
set local role anon;
select throws_ok($$ select public.isiteki_new_key() $$, '42501', null, 'someone without a session cannot even call it');
reset role;

select * from finish();
rollback;
