-- A task that crosses several says all of them at once.
begin;
\ir helpers/setup.psql
select * from no_plan();

select tests.task(tests.ana(), '{"title":"A","day":"2026-12-28","start_time":"09:00"}');
select tests.task(tests.ana(), '{"title":"B","day":"2026-12-28","start_time":"10:00"}');
select is(tests.w(tests.ana(), 'capture', '{"items":[{"title":"Larga","day":"2026-12-28","start_time":"09:30","rings":false}]}') -> 'warnings',
  '["Guardada. Ojo: \"Larga\" se cruza con 2 tareas: \"A\", de 9:00 am a 10:00 am; \"B\", de 10:00 am a 11:00 am."]'::jsonb, 'both are named, in one line');

select tests.task(tests.ana(), '{"title":"C","day":"2026-12-28","start_time":"11:00"}');
select tests.task(tests.ana(), '{"title":"D","day":"2026-12-28","start_time":"12:00"}');
select is(tests.w(tests.ana(), 'capture', '{"items":[{"title":"Todo","day":"2026-12-28","start_time":"09:00","duration_min":300,"rings":false}]}') -> 'warnings' ->> 0,
  'Guardada. Ojo: "Todo" se cruza con 5 tareas: "A", de 9:00 am a 10:00 am; "Larga", de 9:30 am a 10:30 am; "B", de 10:00 am a 11:00 am; y 2 más.', 'three with their hours, and how many more');

select is(tests.w(tests.ana(), 'capture', '{"items":[
    {"title":"Uno","day":"2026-12-29","start_time":"11:00","rings":false},
    {"title":"Dos","day":"2026-12-29","start_time":"11:15","rings":false},
    {"title":"Tres","day":"2026-12-29","start_time":"11:30","rings":false}]}') -> 'warnings',
  '["Guardada. Ojo: \"Uno\" se cruza con 2 tareas: \"Dos\", de 11:15 am a 12:15 pm; \"Tres\", de 11:30 am a 12:30 pm.", "Guardada. Ojo: \"Dos\" se cruza con \"Tres\", de 11:30 am a 12:30 pm."]'::jsonb,
  'written together, each pair is said once');

select is(tests.w(tests.beto(), 'capture', '{"items":[{"title":"Suya","day":"2026-12-28","start_time":"09:00","rings":false}]}') -> 'warnings', '[]'::jsonb,
  'the tasks of someone else are never named');

select * from finish();
rollback;
