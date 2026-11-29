create table cambio_fase (
    id bigint auto_increment primary key,
    torneo_id bigint not null,
    temporada_origen_id bigint not null,
    temporada_destino_id bigint not null,
    fase_origen_id bigint not null unique,
    fase_destino_id bigint not null unique,
    secciones_completadas integer not null default 0 check (secciones_completadas between 0 and 4),
    creado_por bigint not null,
    creado_en datetime(6) not null default current_timestamp(6),
    confirmado_por bigint,
    confirmado_en datetime(6),
    unique (id, torneo_id, fase_origen_id, fase_destino_id),
    foreign key (temporada_origen_id, torneo_id) references temporada (id, torneo_id),
    foreign key (temporada_destino_id, torneo_id) references temporada (id, torneo_id),
    foreign key (fase_origen_id, temporada_origen_id) references fase (id, temporada_id),
    foreign key (fase_destino_id, temporada_destino_id) references fase (id, temporada_id),
    check (fase_origen_id <> fase_destino_id),
    check (
        (confirmado_en is null and confirmado_por is null)
        or (confirmado_en is not null and confirmado_en >= creado_en
            and confirmado_por is not null and secciones_completadas = 4)
    ),
    foreign key (creado_por) references usuario (id),
    foreign key (confirmado_por) references usuario (id)
) engine = InnoDB default character set utf8mb4 collate utf8mb4_0900_bin;

-- La baja que origina el hueco se conserva aunque el alta se produzca en otra división.
create table vacante_cambio_fase (
    id bigint auto_increment primary key,
    cambio_id bigint not null,
    torneo_id bigint not null,
    fase_origen_id bigint not null,
    fase_destino_id bigint not null,
    equipo_baja_id bigint not null,
    expulsion_id bigint unique,
    tipo_sancion varchar(20) not null default 'EXPULSION_EQUIPO' check (tipo_sancion = 'EXPULSION_EQUIPO'),
    unique (cambio_id, equipo_baja_id),
    unique (id, cambio_id),
    unique (id, torneo_id, fase_destino_id),
    foreign key (cambio_id, torneo_id, fase_origen_id, fase_destino_id)
        references cambio_fase (id, torneo_id, fase_origen_id, fase_destino_id),
    foreign key (fase_origen_id, equipo_baja_id) references plaza_fase (fase_id, equipo_id),
    foreign key (expulsion_id, fase_origen_id, equipo_baja_id, tipo_sancion)
        references sancion (id, fase_id, equipo_id, tipo)
) engine = InnoDB default character set utf8mb4 collate utf8mb4_0900_bin;

create table alta_lista_espera (
    entrada_id bigint primary key,
    vacante_id bigint not null unique,
    torneo_id bigint not null,
    fase_destino_id bigint not null,
    equipo_id bigint not null,
    confirmado_por bigint not null,
    confirmado_en datetime(6) not null default current_timestamp(6),
    unique (fase_destino_id, equipo_id),
    foreign key (entrada_id, torneo_id, equipo_id) references lista_espera (id, torneo_id, equipo_id),
    foreign key (vacante_id, torneo_id, fase_destino_id) references vacante_cambio_fase (id, torneo_id, fase_destino_id),
    foreign key (fase_destino_id, equipo_id) references plaza_fase (fase_id, equipo_id),
    foreign key (confirmado_por) references usuario (id)
) engine = InnoDB default character set utf8mb4 collate utf8mb4_0900_bin;

create table movimiento_equipo (
    cambio_id bigint not null,
    equipo_id bigint not null,
    torneo_id bigint not null,
    fase_origen_id bigint not null,
    fase_destino_id bigint not null,
    unidad_origen_id bigint,
    unidad_destino_id bigint,
    tipo varchar(25) not null check (
        tipo in ('PERMANENCIA', 'ASCENSO', 'ASCENSO_POR_VACANTE', 'DESCENSO', 'REPARTO_GRUPOS', 'ALTA', 'BAJA')
    ),
    vacante_id bigint,
    primary key (cambio_id, equipo_id),
    foreign key (cambio_id, torneo_id, fase_origen_id, fase_destino_id)
        references cambio_fase (id, torneo_id, fase_origen_id, fase_destino_id),
    foreign key (unidad_origen_id, fase_origen_id, equipo_id)
        references plaza_fase (unidad_id, fase_id, equipo_id),
    foreign key (unidad_destino_id, fase_destino_id, equipo_id)
        references plaza_fase (unidad_id, fase_id, equipo_id),
    foreign key (vacante_id, cambio_id) references vacante_cambio_fase (id, cambio_id),
    check (
        (tipo = 'ALTA' and unidad_origen_id is null and unidad_destino_id is not null)
        or (tipo = 'BAJA' and unidad_origen_id is not null and unidad_destino_id is null)
        or (tipo not in ('ALTA', 'BAJA') and unidad_origen_id is not null and unidad_destino_id is not null)
    ),
    check (tipo not in ('ALTA', 'ASCENSO_POR_VACANTE', 'BAJA') or vacante_id is not null)
) engine = InnoDB default character set utf8mb4 collate utf8mb4_0900_bin;

create table sorteo (
    id bigint auto_increment primary key,
    fase_id bigint not null,
    unidad_id bigint,
    jornada_id bigint,
    tipo varchar(25) not null check (tipo in ('GRUPOS_INICIALES', 'DESEMPATE_DIVISION', 'DESEMPATE_ENTRE_GRUPOS')),
    -- Para desempates, identifica la clasificación sobre la que se hizo el sorteo.
    clave_clasificacion varchar(128),
    realizado_en datetime(6) not null default current_timestamp(6),
    realizado_por bigint,
    unique (id, fase_id),
    unique (fase_id, clave_clasificacion),
    foreign key (unidad_id, fase_id) references unidad_fase (id, fase_id),
    foreign key (jornada_id, fase_id) references jornada (id, fase_id),
    check (
        (tipo = 'GRUPOS_INICIALES' and unidad_id is null and jornada_id is null and clave_clasificacion is null)
        or (tipo = 'DESEMPATE_DIVISION' and unidad_id is not null and clave_clasificacion is not null)
        or (tipo = 'DESEMPATE_ENTRE_GRUPOS' and unidad_id is null and clave_clasificacion is not null)
    ),
    foreign key (fase_id) references fase (id),
    foreign key (realizado_por) references usuario (id)
) engine = InnoDB default character set utf8mb4 collate utf8mb4_0900_bin;

create table resultado_sorteo (
    sorteo_id bigint not null,
    fase_id bigint not null,
    equipo_id bigint not null,
    orden integer not null check (orden > 0),
    primary key (sorteo_id, equipo_id),
    unique (sorteo_id, orden),
    foreign key (sorteo_id, fase_id) references sorteo (id, fase_id),
    foreign key (fase_id, equipo_id) references plaza_fase (fase_id, equipo_id)
) engine = InnoDB default character set utf8mb4 collate utf8mb4_0900_bin;

-- Conserva la clasificación que se usó para cerrar la fase.
create table clasificacion_cierre (
    unidad_id bigint not null,
    fase_id bigint not null,
    equipo_id bigint not null,
    posicion integer not null check (posicion > 0),
    puntos bigint not null,
    sorteo_id bigint,
    primary key (unidad_id, equipo_id),
    unique (unidad_id, posicion),
    foreign key (unidad_id, fase_id, equipo_id) references plaza_fase (unidad_id, fase_id, equipo_id),
    foreign key (sorteo_id, fase_id) references sorteo (id, fase_id),
    foreign key (sorteo_id, equipo_id) references resultado_sorteo (sorteo_id, equipo_id)
) engine = InnoDB default character set utf8mb4 collate utf8mb4_0900_bin;

-- Totales para ordenar la clasificación. Cuenta todas las actas registradas.
create view balance_equipo_fase as
select plaza.fase_id, plaza.unidad_id, plaza.equipo_id,
    coalesce(resultados.partidos, 0) as partidos,
    coalesce(resultados.ganados, 0) as ganados,
    coalesce(resultados.empatados, 0) as empatados,
    coalesce(resultados.perdidos, 0) as perdidos,
    coalesce(resultados.goles_favor, 0) as goles_favor,
    coalesce(resultados.goles_contra, 0) as goles_contra,
    coalesce(resultados.goles_favor, 0) - coalesce(resultados.goles_contra, 0) as diferencia_goles,
    coalesce(descuentos.puntos, 0) as puntos_deducidos,
    3 * coalesce(resultados.ganados, 0) + coalesce(resultados.empatados, 0)
        - coalesce(descuentos.puntos, 0) as puntos,
    coalesce(tarjetas.peso, 0) as peso_tarjetas
from plaza_fase plaza
left join (
    select fase_id, equipo_id, count(*) as partidos,
        sum(case when a_favor > en_contra then 1 else 0 end) as ganados,
        sum(case when a_favor = en_contra then 1 else 0 end) as empatados,
        sum(case when a_favor < en_contra then 1 else 0 end) as perdidos,
        sum(a_favor) as goles_favor, sum(en_contra) as goles_contra
    from (
        select fase_id, local_id as equipo_id, goles_local as a_favor, goles_visitante as en_contra from acta
        union all
        select fase_id, visitante_id, goles_visitante, goles_local from acta
    ) marcadores
    group by fase_id, equipo_id
) resultados on resultados.fase_id = plaza.fase_id and resultados.equipo_id = plaza.equipo_id
left join (
    select fase_id, equipo_id, sum(puntos_deducidos) as puntos
    from sancion
    where tipo = 'DEDUCCION_PUNTOS' and anulada_en is null
    group by fase_id, equipo_id
) descuentos on descuentos.fase_id = plaza.fase_id and descuentos.equipo_id = plaza.equipo_id
left join (
    select fase_id, equipo_id, sum(peso_tarjetas) as peso
    from estadistica_jugador_fase
    group by fase_id, equipo_id
) tarjetas on tarjetas.fase_id = plaza.fase_id and tarjetas.equipo_id = plaza.equipo_id
where plaza.tipo = 'EQUIPO';
