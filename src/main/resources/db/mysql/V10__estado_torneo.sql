alter table torneo add column estado varchar(30) not null default 'CREADO';

update torneo
set estado = case
    when exists (
        select 1 from temporada t
        where t.torneo_id = torneo.id and t.estado in ('ACTIVA', 'TERMINADA')
    ) or exists (
        select 1 from temporada t join fase f on f.temporada_id = t.id
        where t.torneo_id = torneo.id and f.estado in ('ABIERTA', 'CERRADA')
    ) then 'EN_CURSO'
    when exists (
        select 1 from temporada t join fase f on f.temporada_id = t.id
        join unidad_fase u on u.fase_id = f.id
        where t.torneo_id = torneo.id and t.numero = 1 and f.numero = 1 and u.grupo is not null
    ) then 'CONFIGURANDO_CALENDARIO'
    when exists (
        select 1 from inscripcion_temporada i where i.torneo_id = torneo.id
    ) then 'INSCRIPCIONES_ABIERTAS'
    else 'CREADO'
end;

alter table torneo add constraint ck_estado_torneo
    check (estado in ('CREADO', 'INSCRIPCIONES_ABIERTAS', 'CONFIGURANDO_GRUPOS', 'CONFIGURANDO_CALENDARIO', 'EN_CURSO'));
