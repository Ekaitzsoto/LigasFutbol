create table plantilla_fase (
    fase_id bigint not null,
    equipo_id bigint not null,
    capitan_id bigint,
    estado varchar(20) not null default 'EN_PREPARACION',
    confirmada_en datetime(6),
    confirmada_por bigint,
    primary key (fase_id, equipo_id),
    foreign key (fase_id, equipo_id) references plaza_fase (fase_id, equipo_id),
    check (
        (estado = 'EN_PREPARACION' and confirmada_en is null and confirmada_por is null)
        or (estado = 'PENDIENTE' and capitan_id is not null and confirmada_en is null and confirmada_por is null)
        or (estado = 'CONFIRMADA' and capitan_id is not null and confirmada_en is not null)
    ),
    foreign key (confirmada_por) references usuario (id)
) engine = InnoDB default character set utf8mb4 collate utf8mb4_0900_bin;

create table ficha_plantilla (
    fase_id bigint not null,
    jugador_id bigint not null,
    equipo_id bigint not null,
    dorsal integer not null check (dorsal between 1 and 99),
    primary key (fase_id, jugador_id),
    unique (fase_id, jugador_id, equipo_id),
    unique (fase_id, equipo_id, dorsal),
    foreign key (fase_id, equipo_id) references plantilla_fase (fase_id, equipo_id),
    foreign key (jugador_id) references jugador (id)
) engine = InnoDB default character set utf8mb4 collate utf8mb4_0900_bin;

-- La ficha pertenece a la plantilla y el capitán debe ser una de sus fichas.
alter table plantilla_fase add constraint fk_plantilla_capitan
    foreign key (fase_id, capitan_id, equipo_id) references ficha_plantilla (fase_id, jugador_id, equipo_id);

create table traspaso (
    id bigint auto_increment primary key,
    fase_id bigint not null,
    jugador_id bigint not null,
    equipo_origen_id bigint not null,
    equipo_destino_id bigint not null,
    dorsal_anterior integer not null check (dorsal_anterior between 1 and 99),
    dorsal_nuevo integer not null check (dorsal_nuevo between 1 and 99),
    registrado_por bigint not null,
    registrado_en datetime(6) not null default current_timestamp(6),
    foreign key (fase_id, equipo_origen_id) references plantilla_fase (fase_id, equipo_id),
    foreign key (fase_id, equipo_destino_id) references plantilla_fase (fase_id, equipo_id),
    check (equipo_origen_id <> equipo_destino_id),
    foreign key (jugador_id) references jugador (id),
    foreign key (registrado_por) references usuario (id),
    index ix_traspaso_jugador (jugador_id, registrado_en)
) engine = InnoDB default character set utf8mb4 collate utf8mb4_0900_bin;

create table campo (
    id bigint auto_increment primary key,
    nombre varchar(160) not null check (trim(nombre) <> ''),
    ubicacion varchar(255)
) engine = InnoDB default character set utf8mb4 collate utf8mb4_0900_bin;

create table campo_temporada (
    temporada_id bigint not null,
    campo_id bigint not null,
    primary key (temporada_id, campo_id),
    foreign key (temporada_id) references temporada (id),
    foreign key (campo_id) references campo (id)
) engine = InnoDB default character set utf8mb4 collate utf8mb4_0900_bin;

create table jornada (
    id bigint auto_increment primary key,
    fase_id bigint not null,
    numero integer not null check (numero > 0),
    fecha date,
    iniciada_en datetime(6),
    unique (fase_id, numero),
    unique (id, fase_id),
    check (iniciada_en is null or fecha is not null),
    foreign key (fase_id) references fase (id)
) engine = InnoDB default character set utf8mb4 collate utf8mb4_0900_bin;

create table partido (
    id bigint auto_increment primary key,
    torneo_id bigint not null,
    temporada_id bigint not null,
    fase_id bigint not null,
    jornada_id bigint not null,
    unidad_id bigint not null,
    local_id bigint not null,
    visitante_id bigint not null,
    campo_id bigint,
    inicio_previsto datetime(6),
    fin_reserva datetime(6),
    disputado_en datetime(6),
    equipo_menor_id bigint not null,
    equipo_mayor_id bigint not null,
    unique (id, fase_id),
    unique (id, temporada_id),
    unique (id, torneo_id),
    unique (id, fase_id, local_id, visitante_id),
    unique (unidad_id, equipo_menor_id, equipo_mayor_id),
    foreign key (temporada_id, torneo_id) references temporada (id, torneo_id),
    foreign key (fase_id, temporada_id) references fase (id, temporada_id),
    foreign key (jornada_id, fase_id) references jornada (id, fase_id),
    foreign key (unidad_id, fase_id, local_id) references plaza_fase (unidad_id, fase_id, equipo_id),
    foreign key (unidad_id, fase_id, visitante_id) references plaza_fase (unidad_id, fase_id, equipo_id),
    foreign key (temporada_id, campo_id) references campo_temporada (temporada_id, campo_id),
    check (equipo_menor_id < equipo_mayor_id and (
        (equipo_menor_id = local_id and equipo_mayor_id = visitante_id)
        or (equipo_menor_id = visitante_id and equipo_mayor_id = local_id)
    )),
    check (
        (campo_id is null and inicio_previsto is null and fin_reserva is null and disputado_en is null)
        or (campo_id is not null and inicio_previsto is not null and fin_reserva is not null
            and fin_reserva > inicio_previsto)
    ),
    index ix_partido_jornada (jornada_id, unidad_id),
    index ix_partido_calendario (fase_id, inicio_previsto),
    index ix_partido_campo (campo_id, inicio_previsto, fin_reserva)
) engine = InnoDB default character set utf8mb4 collate utf8mb4_0900_bin;

create table descanso_jornada (
    jornada_id bigint not null,
    fase_id bigint not null,
    unidad_id bigint not null,
    equipo_id bigint not null,
    plaza_descanso integer not null,
    tipo_plaza varchar(10) not null default 'DESCANSO' check (tipo_plaza = 'DESCANSO'),
    primary key (jornada_id, equipo_id),
    unique (jornada_id, unidad_id, plaza_descanso),
    unique (unidad_id, equipo_id, plaza_descanso),
    foreign key (jornada_id, fase_id) references jornada (id, fase_id),
    foreign key (unidad_id, fase_id, equipo_id) references plaza_fase (unidad_id, fase_id, equipo_id),
    foreign key (unidad_id, plaza_descanso, tipo_plaza) references plaza_fase (unidad_id, numero, tipo)
) engine = InnoDB default character set utf8mb4 collate utf8mb4_0900_bin;

create table asignacion_arbitral (
    partido_id bigint primary key,
    torneo_id bigint not null,
    arbitro_id bigint not null,
    rol varchar(20) not null default 'ARBITRO' check (rol = 'ARBITRO'),
    asignado_por bigint not null,
    asignado_en datetime(6) not null default current_timestamp(6),
    foreign key (partido_id, torneo_id) references partido (id, torneo_id),
    foreign key (torneo_id, arbitro_id, rol) references usuario_rol_torneo (torneo_id, usuario_id, rol),
    foreign key (asignado_por) references usuario (id)
) engine = InnoDB default character set utf8mb4 collate utf8mb4_0900_bin;
