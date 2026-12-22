-- Alarms of tasks: what the phone is told to ring. Today is Mon 2026-12-21, 10:00.
begin;
\ir helpers/setup.psql
select * from no_plan();
create function tests.org(p jsonb) returns jsonb language sql as
  $$ select tests.w(tests.ana(), 'organize', jsonb_build_object('changes', p)) $$;
create function tests.alarms(p uuid) returns text language sql as
  $$ select coalesce(string_agg(x ->> 'title', ',' order by n), '') from jsonb_array_elements(app.run(p, 'alarms', '{}') -> 'items') with ordinality as y(x, n) $$;
create temp table a as select tests.task(tests.ana(), '{"title":"Banco","day":"2026-12-22","start_time":"15:00"}') as banco,
                              tests.task(tests.ana(), '{"title":"Dentista","day":"2026-12-21","start_time":"17:00"}') as dentista,
                              tests.task(tests.ana(), '{"title":"Suelta"}') as suelta;
select is(tests.alarms(tests.ana()), '', 'an hour alone never rings');
select is((tests.org(jsonb_build_array(jsonb_build_object('action','editar','id',(select suelta from a),'rings',true)))) ->> 'code', 'INVALID_INPUT', 'an alarm without an hour is refused');
select is((tests.org(jsonb_build_array(jsonb_build_object('action','editar','id',(select banco from a),'rings',true)))) ->> 'ok', 'true', 'the switch goes on');
select is((tests.org(jsonb_build_array(
  jsonb_build_object('action','mover','id',(select suelta from a),'place','day','day','2026-12-21','start_time','12:00','duration_min',30),
  jsonb_build_object('action','editar','id',(select suelta from a),'rings',true)))) ->> 'ok', 'true', 'hour and alarm go in one request');
select tests.org(jsonb_build_array(jsonb_build_object('action','editar','id',(select dentista from a),'rings',true)));
select is(tests.alarms(tests.ana()), 'Suelta,Dentista,Banco', 'the phone gets them in order');
select is(tests.alarms(tests.beto()), '', 'and never those of someone else');
select tests.org(jsonb_build_array(jsonb_build_object('action','mover','id',(select banco from a),'day','2026-12-23')));
select is((app.run(tests.ana(), 'alarms', '{}')) -> 'items' -> 2 ->> 'day', '2026-12-23', 'moved of day, the alarm goes with it');
select tests.w(tests.ana(), 'complete', jsonb_build_object('id', (select dentista from a)));
select tests.org(jsonb_build_array(jsonb_build_object('action','eliminar','id',(select suelta from a))));
select is(tests.alarms(tests.ana()), 'Banco', 'done or deleted: it does not ring');
select tests.org(jsonb_build_array(jsonb_build_object('action','mover','id',(select banco from a),'start_time',null)));
select tests.org(jsonb_build_array(jsonb_build_object('action','mover','id',(select banco from a),'start_time','16:00')));
select is(tests.alarms(tests.ana()), '', 'without its hour the alarm goes off, and does not come back alone');
select tests.org(jsonb_build_array(jsonb_build_object('action','editar','id',(select banco from a),'rings',true)));
select tests.at('2026-12-24 09:00:00');
select is(tests.alarms(tests.ana()), '', 'a past day does not ring');
select * from finish();
rollback;