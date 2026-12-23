-- A task with an hour rings, also when Claude notes it. Today is Mon 2026-12-21, 10:00.
begin;
\ir helpers/setup.psql
select * from no_plan();
create function tests.cap(p jsonb) returns jsonb language sql as
  $$ select tests.w(tests.ana(), 'capture', jsonb_build_object('items', p)) $$;
create function tests.org(p jsonb) returns jsonb language sql as
  $$ select tests.w(tests.ana(), 'organize', jsonb_build_object('changes', p)) $$;
create function tests.rings(p text) returns boolean language sql as
  $$ select rings from public.tasks where user_id = tests.ana() and title = p $$;
create function tests.id(p text) returns uuid language sql as
  $$ select id from public.tasks where user_id = tests.ana() and title = p $$;
select is((tests.cap('[{"title":"Banco","day":"2026-12-22","start_time":"15:00"}]')) ->> 'message',
  'Guardé 1 tarea con su día. Una sonará a su hora.', 'the answer says it rings');
select is(tests.rings('Banco'), true, 'noted with its hour: it rings');
select is((app.run(tests.ana(), 'alarms', '{}')) -> 'items' -> 0 ->> 'title', 'Banco', 'and the phone is told');
select tests.cap('[{"title":"Callada","day":"2026-12-22","start_time":"17:00","rings":false},{"title":"Suelta"},{"title":"Con dia","day":"2026-12-22"}]');
select is(tests.rings('Callada'), false, 'asked not to: it does not');
select is(tests.rings('Con dia'), null, 'a day without an hour has no alarm');
select is((tests.cap('[{"title":"Mal","rings":true}]')) ->> 'code', 'INVALID_INPUT', 'an alarm without an hour is refused');
select is(((tests.cap('[{"title":"Tarde","day":"2026-12-21","start_time":"09:00"}]')) ->> 'message') like '%sonar%', false, 'an hour already past is not promised');
select tests.org(jsonb_build_array(jsonb_build_object('action','mover','id',tests.id('Suelta'),'day','2026-12-23','start_time','09:00')));
select is(tests.rings('Suelta'), true, 'an hour put for the first time rings');
select tests.org(jsonb_build_array(jsonb_build_object('action','mover','id',tests.id('Callada'),'start_time','18:00')));
select is(tests.rings('Callada'), false, 'one that was off stays off when its hour changes');
select tests.org(jsonb_build_array(jsonb_build_object('action','mover','id',tests.id('Con dia'),'day','2026-12-22','start_time','11:00'),
                                   jsonb_build_object('action','editar','id',tests.id('Con dia'),'rings',false)));
select is(tests.rings('Con dia'), false, 'hour without alarm goes in one request');
select is((tests.cap('[{"title":"Ya","day":"2026-12-21","start_time":"10:30","duration_min":30}]')) -> 'warnings' ->> 0,
  '"Ya" suena pronto, a las 10:30 am. Abre Isiteki para que el teléfono se entere a tiempo.', 'within the hour: it says to open the app');
select is((tests.cap('[{"title":"Luego","day":"2026-12-21","start_time":"11:30"}]')) -> 'warnings', '[]'::jsonb, 'later than that: no warning');
select is(tests.w(tests.ana(), 'organize', jsonb_build_object('changes', jsonb_build_array(jsonb_build_object('action','mover','id',tests.id('Banco'),'day','2026-12-24')))) -> 'warnings' ->> 0
  like '%Abre Isiteki%', true, 'moving one that rings warns');
select * from finish();
rollback;