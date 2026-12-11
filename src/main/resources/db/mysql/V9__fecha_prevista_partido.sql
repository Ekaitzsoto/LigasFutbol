alter table partido add column fecha_prevista date;

update partido
set fecha_prevista = (select jornada.fecha from jornada where jornada.id = partido.jornada_id)
where inicio_previsto is null;
