-- Spec 08, part A: priority, and a duration without an hour.
begin;
\ir helpers/setup.psql
select * from no_plan();

create function tests.org(p jsonb) returns jsonb language sql as
  $$ select tests.w(tests.ana(), 'organize', jsonb_build_object('changes', jsonb_build_array(p))) $$;

-- ------------------------------------------------------------- priority
create temp table x as select
  tests.task(tests.ana(), '{"title":"Normal"}') as plain,
  tests.task(tests.ana(), '{"title":"Urgente","priority":1}') as top;
select is((tests.get((select plain from x))).priority, 4::smallint, 'without saying it, the priority is 4');
select is((tests.get((select top from x))).priority, 1::smallint, 'the priority asked for is kept');
select is(tests.w(tests.ana(), 'capture', '{"items":[{"title":"Mala","priority":5}]}') ->> 'message',
  'La prioridad va de 1 (la más alta) a 4 (la normal).', 'there is no priority 5');
select is(tests.w(tests.ana(), 'capture', '{"items":[{"title":"Mala","priority":"alta"}]}') ->> 'code', 'INVALID_INPUT', 'nor a word');
select is((tests.org(jsonb_build_object('action','editar','id',(select plain from x),'priority',2))) -> 'changed' -> 0 ->> 'priority',
  '2', 'it changes, and the answer brings it');
select is((tests.org(jsonb_build_object('action','editar','id',(select plain from x),'title','Otro'))) -> 'changed' -> 0 ->> 'priority',
  '2', 'changing the title keeps it');
select tests.org(jsonb_build_object('action','editar','id',(select plain from x),'priority',null));
select is((tests.get((select plain from x))).priority, 4::smallint, 'null takes it back to normal');
select is(app.run(tests.ana(), 'inbox', '{}') -> 'items' -> 0 ? 'priority', true, 'the lists bring it');
select tests.w(tests.ana(), 'complete', jsonb_build_object('id', (select top from x)));
select tests.w(tests.ana(), 'complete', jsonb_build_object('id', (select top from x), 'done', false));
select is((tests.get((select top from x))).priority, 1::smallint, 'done and undone, it is the same');

-- ------------------------------------------------ duration without an hour
create temp table d as select tests.task(tests.ana(), '{"title":"Leer","duration_min":45}') as id;
select is((tests.get((select id from d))).duration_min, 45::smallint, 'a task of the Inbox may say how long it takes');
select is((tests.get((select id from d))).rings, null, 'and it does not ring');
select tests.org(jsonb_build_object('action','mover','id',(select id from d),'day','2026-12-23'));
select is((tests.get((select id from d))).duration_min, 45::smallint, 'it goes with it to a day');
select tests.org(jsonb_build_object('action','mover','id',(select id from d),'start_time','10:00'));
select is((tests.get((select id from d))).duration_min, 45::smallint, 'and an hour keeps it');
select ok((tests.get((select id from d))).rings, 'with its hour it rings');
select tests.org(jsonb_build_object('action','mover','id',(select id from d),'start_time',null));
select is((tests.get((select id from d))).duration_min, null, 'taking the hour away takes the stretch too');
select tests.org(jsonb_build_object('action','editar','id',(select id from d),'duration_min',15));
select is((tests.get((select id from d))).duration_min, 15::smallint, 'it can be put again without an hour');
select tests.org(jsonb_build_object('action','editar','id',(select id from d),'duration_min',null));
select is((tests.get((select id from d))).duration_min, null, 'and taken away');
select is((tests.org(jsonb_build_object('action','editar','id',(select id from d),'rings',true))) ->> 'code', 'INVALID_INPUT', 'an alarm still needs an hour');
select tests.org(jsonb_build_object('action','mover','id',(select id from d),'start_time','10:00','duration_min',null));
select is((tests.get((select id from d))).duration_min, 60::smallint, 'an hour without a duration takes one hour');

-- ------------------------------------------------ crossing is said, not refused
select tests.task(tests.ana(), '{"title":"Encima","day":"2026-12-23","start_time":"10:30"}');
select is((tests.org(jsonb_build_object('action','editar','id',(select id from d),'title','Leer más'))) -> 'warnings', '[]'::jsonb,
  'a new title does not say the crossing again');
select ok((tests.org(jsonb_build_object('action','editar','id',(select id from d),'duration_min',90))) -> 'warnings' ->> 0 like '%se cruza con "Encima"%',
  'a longer stretch does');
select is(jsonb_array_length((app.run(tests.ana(), 'day', '{"day":"2026-12-23","duration_min":30}')) -> 'free_slots'), 2, 'the free stretches still count both');

-- Someone else never sees or changes a priority that is not theirs.
select is((tests.w(tests.beto(), 'organize', jsonb_build_object('changes', jsonb_build_array(
  jsonb_build_object('action','editar','id',(select top from x),'priority',3))))) ->> 'code', 'NOT_FOUND', 'nobody else changes it');

select * from finish();
rollback;
