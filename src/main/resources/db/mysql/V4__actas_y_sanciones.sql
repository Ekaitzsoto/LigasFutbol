create table acta (
    partido_id bigint primary key,
    fase_id bigint not null,
    local_id bigint not null,
    visitante_id bigint not null,
    tipo varchar(15) not null check (tipo in ('ORDINARIA', 'ADMINISTRATIVA')),
    goles_local integer not null check (goles_local >= 0),
    goles_visitante integer not null check (goles_visitante >= 0),
    incidencias text,
    registrada_en datetime(6) not null default current_timestamp(6),
    registrada_por bigint,
    validada_en datetime(6),
    validada_por bigint,
    modo_validacion varchar(25) check (
        modo_validacion in ('MANUAL', 'SIGUIENTE_PARTIDO', 'CIERRE_TEMPORADA', 'EXPULSION_EQUIPO')
    ),
    partido_disparador_id bigint,
    expulsion_id bigint,
    equipo_expulsado_id bigint,
    tipo_sancion_expulsion varchar(20) not null default 'EXPULSION_EQUIPO'
        check (tipo_sancion_expulsion = 'EXPULSION_EQUIPO'),
    unique (partido_id, fase_id, local_id, visitante_id),
    foreign key (partido_id, fase_id, local_id, visitante_id)
        references partido (id, fase_id, local_id, visitante_id),
    foreign key (partido_disparador_id, fase_id) references partido (id, fase_id),
    check (
        (validada_en is null and modo_validacion is null and validada_por is null and partido_disparador_id is null)
        or (
            validada_en is not null and validada_en >= registrada_en and modo_validacion is not null
            and (
                (modo_validacion = 'MANUAL' and validada_por is not null and partido_disparador_id is null)
                or (modo_validacion = 'SIGUIENTE_PARTIDO' and validada_por is null
                    and partido_disparador_id is not null and partido_disparador_id <> partido_id)
                or (modo_validacion in ('CIERRE_TEMPORADA', 'EXPULSION_EQUIPO')
                    and validada_por is null and partido_disparador_id is null)
            )
        )
    ),
    check (
        (tipo = 'ORDINARIA' and registrada_por is not null and expulsion_id is null and equipo_expulsado_id is null
            and (modo_validacion is null or modo_validacion <> 'EXPULSION_EQUIPO'))
        or (tipo = 'ADMINISTRATIVA' and expulsion_id is not null and equipo_expulsado_id is not null
            and modo_validacion is not null and modo_validacion = 'EXPULSION_EQUIPO' and validada_en is not null
            and (
                (equipo_expulsado_id = local_id and goles_local = 0 and goles_visitante = 3)
                or (equipo_expulsado_id = visitante_id and goles_local = 3 and goles_visitante = 0)
            ))
    ),
    foreign key (registrada_por) references usuario (id),
    foreign key (validada_por) references usuario (id),
    index ix_acta_expulsion (expulsion_id)
) engine = InnoDB default character set utf8mb4 collate utf8mb4_0900_bin;

create table participacion_acta (
    partido_id bigint not null,
    jugador_id bigint not null,
    fase_id bigint not null,
    equipo_id bigint not null,
    local_id bigint not null,
    visitante_id bigint not null,
    nombre_en_acta varchar(160) not null check (trim(nombre_en_acta) <> ''),
    dorsal_en_acta integer not null check (dorsal_en_acta between 1 and 99),
    primary key (partido_id, jugador_id),
    unique (partido_id, jugador_id, fase_id),
    unique (partido_id, equipo_id, dorsal_en_acta),
    foreign key (partido_id, fase_id, local_id, visitante_id)
        references acta (partido_id, fase_id, local_id, visitante_id),
    foreign key (fase_id, jugador_id, equipo_id) references ficha_plantilla (fase_id, jugador_id, equipo_id),
    check (equipo_id in (local_id, visitante_id)),
    index ix_participacion_jugador (jugador_id, fase_id)
) engine = InnoDB default character set utf8mb4 collate utf8mb4_0900_bin;

create table gol_acta (
    id bigint auto_increment primary key,
    partido_id bigint not null,
    jugador_id bigint not null,
    minuto integer check (minuto >= 0),
    foreign key (partido_id, jugador_id) references participacion_acta (partido_id, jugador_id)
) engine = InnoDB default character set utf8mb4 collate utf8mb4_0900_bin;

create table tarjeta_acta (
    id bigint auto_increment primary key,
    partido_id bigint not null,
    jugador_id bigint not null,
    fase_id bigint not null,
    tipo varchar(20) not null check (tipo in ('AMARILLA', 'SEGUNDA_AMARILLA', 'ROJA_DIRECTA')),
    minuto integer check (minuto >= 0),
    primera_amarilla_id bigint,
    tipo_primera varchar(20) not null default 'AMARILLA' check (tipo_primera = 'AMARILLA'),
    unique (partido_id, jugador_id, tipo),
    unique (id, partido_id, jugador_id, tipo),
    unique (id, fase_id, jugador_id, tipo),
    foreign key (partido_id, jugador_id, fase_id) references participacion_acta (partido_id, jugador_id, fase_id),
    foreign key (primera_amarilla_id, partido_id, jugador_id, tipo_primera)
        references tarjeta_acta (id, partido_id, jugador_id, tipo),
    check ((tipo = 'SEGUNDA_AMARILLA' and primera_amarilla_id is not null)
        or (tipo <> 'SEGUNDA_AMARILLA' and primera_amarilla_id is null))
) engine = InnoDB default character set utf8mb4 collate utf8mb4_0900_bin;

create table sancion (
    id bigint auto_increment primary key,
    temporada_id bigint not null,
    fase_id bigint not null,
    tipo varchar(20) not null check (tipo in ('SUSPENSION_JUGADOR', 'DEDUCCION_PUNTOS', 'EXPULSION_EQUIPO')),
    jugador_id bigint,
    equipo_id bigint,
    partidos_impuestos integer,
    puntos_deducidos integer,
    tarjeta_id bigint unique,
    tipo_tarjeta varchar(20) check (tipo_tarjeta in ('SEGUNDA_AMARILLA', 'ROJA_DIRECTA')),
    motivo text not null check (trim(motivo) <> ''),
    registrada_por bigint not null,
    registrada_en datetime(6) not null default current_timestamp(6),
    anulada_por bigint,
    anulada_en datetime(6),
    equipo_expulsado_vigente bigint
        generated always as (case when tipo = 'EXPULSION_EQUIPO' and anulada_en is null then equipo_id end) virtual,
    constraint uq_expulsion_vigente unique (fase_id, equipo_expulsado_vigente),
    unique (id, temporada_id, tipo),
    unique (id, fase_id, equipo_id, tipo),
    foreign key (fase_id, temporada_id) references fase (id, temporada_id),
    foreign key (fase_id, equipo_id) references plaza_fase (fase_id, equipo_id),
    foreign key (tarjeta_id, fase_id, jugador_id, tipo_tarjeta)
        references tarjeta_acta (id, fase_id, jugador_id, tipo),
    check (
        (tipo = 'SUSPENSION_JUGADOR' and jugador_id is not null and equipo_id is null
            and partidos_impuestos is not null and partidos_impuestos > 0 and puntos_deducidos is null)
        or (tipo = 'DEDUCCION_PUNTOS' and equipo_id is not null and jugador_id is null
            and puntos_deducidos is not null and puntos_deducidos > 0 and partidos_impuestos is null)
        or (tipo = 'EXPULSION_EQUIPO' and equipo_id is not null and jugador_id is null
            and partidos_impuestos is null and puntos_deducidos is null)
    ),
    check (
        (tarjeta_id is null and tipo_tarjeta is null)
        or (tipo = 'SUSPENSION_JUGADOR' and tarjeta_id is not null and tipo_tarjeta is not null)
    ),
    check (
        (anulada_en is null and anulada_por is null)
        or (anulada_en is not null and anulada_por is not null and anulada_en >= registrada_en)
    ),
    foreign key (jugador_id) references jugador (id),
    foreign key (registrada_por) references usuario (id),
    foreign key (anulada_por) references usuario (id),
    index ix_sancion_jugador (jugador_id, temporada_id),
    index ix_sancion_equipo (fase_id, equipo_id, tipo)
) engine = InnoDB default character set utf8mb4 collate utf8mb4_0900_bin;

-- El acta puede originar sanciones y también referenciar una expulsión de equipo.
alter table acta add constraint fk_acta_expulsion
    foreign key (expulsion_id, fase_id, equipo_expulsado_id, tipo_sancion_expulsion)
        references sancion (id, fase_id, equipo_id, tipo);

create table cumplimiento_sancion (
    sancion_id bigint not null,
    partido_id bigint not null,
    temporada_id bigint not null,
    tipo_sancion varchar(20) not null default 'SUSPENSION_JUGADOR' check (tipo_sancion = 'SUSPENSION_JUGADOR'),
    computado_en datetime(6) not null default current_timestamp(6),
    primary key (sancion_id, partido_id),
    foreign key (sancion_id, temporada_id, tipo_sancion) references sancion (id, temporada_id, tipo),
    foreign key (partido_id, temporada_id) references partido (id, temporada_id),
    foreign key (partido_id) references acta (partido_id)
) engine = InnoDB default character set utf8mb4 collate utf8mb4_0900_bin;

create view saldo_suspension as
select sancion.id as sancion_id, sancion.jugador_id, sancion.temporada_id, sancion.partidos_impuestos,
    coalesce(cumplimiento.partidos, 0) as partidos_cumplidos,
    case
        when sancion.anulada_en is not null or temporada.estado = 'TERMINADA' then 0
        else greatest(sancion.partidos_impuestos - coalesce(cumplimiento.partidos, 0), 0)
    end as partidos_pendientes,
    case
        when sancion.anulada_en is not null then 'ANULADA'
        when sancion.partidos_impuestos <= coalesce(cumplimiento.partidos, 0) then 'CUMPLIDA'
        when temporada.estado = 'TERMINADA' then 'CADUCADA'
        else 'ACTIVA'
    end as estado
from sancion
join temporada on temporada.id = sancion.temporada_id
left join (
    select sancion_id, count(*) as partidos
    from cumplimiento_sancion
    group by sancion_id
) cumplimiento on cumplimiento.sancion_id = sancion.id
where sancion.tipo = 'SUSPENSION_JUGADOR';

create view estadistica_jugador_fase as
select ficha.fase_id, ficha.equipo_id, ficha.jugador_id, count(participacion.partido_id) as partidos,
    coalesce(sum(goles.total), 0) as goles,
    coalesce(sum(tarjetas.amarillas), 0) as amarillas,
    coalesce(sum(tarjetas.rojas_directas), 0) as rojas_directas,
    coalesce(sum(tarjetas.expulsiones_por_doble_amarilla), 0) as expulsiones_por_doble_amarilla,
    coalesce(sum(tarjetas.peso), 0) as peso_tarjetas
from ficha_plantilla ficha
left join participacion_acta participacion
    on participacion.fase_id = ficha.fase_id and participacion.jugador_id = ficha.jugador_id
left join (
    select partido_id, jugador_id, count(*) as total
    from gol_acta
    group by partido_id, jugador_id
) goles on goles.partido_id = participacion.partido_id and goles.jugador_id = participacion.jugador_id
left join (
    select partido_id, jugador_id,
        sum(case when tipo in ('AMARILLA', 'SEGUNDA_AMARILLA') then 1 else 0 end) as amarillas,
        sum(case when tipo = 'ROJA_DIRECTA' then 1 else 0 end) as rojas_directas,
        sum(case when tipo = 'SEGUNDA_AMARILLA' then 1 else 0 end) as expulsiones_por_doble_amarilla,
        sum(case when tipo = 'AMARILLA' then 1 else 2 end) as peso
    from tarjeta_acta
    group by partido_id, jugador_id
) tarjetas on tarjetas.partido_id = participacion.partido_id and tarjetas.jugador_id = participacion.jugador_id
group by ficha.fase_id, ficha.equipo_id, ficha.jugador_id;
