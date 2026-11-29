create table torneo (
    id bigint auto_increment primary key,
    nombre varchar(120) not null,
    zona_horaria varchar(64) not null,
    formato varchar(20) not null check (formato = 'POR_GRUPOS'),
    minutos_reserva integer not null check (minutos_reserva > 0),
    maximo_fichas integer not null check (maximo_fichas between 1 and 99)
) engine = InnoDB default character set utf8mb4 collate utf8mb4_0900_bin;

create table temporada (
    id bigint auto_increment primary key,
    torneo_id bigint not null,
    numero integer not null check (numero > 0),
    nombre varchar(120) not null,
    estado varchar(20) not null check (estado in ('EN_PREPARACION', 'ACTIVA', 'TERMINADA')),
    minutos_reserva integer not null check (minutos_reserva > 0),
    maximo_fichas integer not null check (maximo_fichas between 1 and 99),
    torneo_sin_terminar bigint
        generated always as (case when estado <> 'TERMINADA' then torneo_id end) virtual,
    constraint uq_temporada_sin_terminar unique (torneo_sin_terminar),
    constraint uq_temporada_torneo unique (id, torneo_id),
    unique (torneo_id, numero),
    foreign key (torneo_id) references torneo (id)
) engine = InnoDB default character set utf8mb4 collate utf8mb4_0900_bin;

create table fase (
    id bigint auto_increment primary key,
    temporada_id bigint not null,
    numero integer not null check (numero > 0),
    estado varchar(20) not null check (estado in ('EN_PREPARACION', 'ABIERTA', 'CERRADA')),
    abierta_en datetime(6),
    cierre_fichas_en datetime(6),
    cerrada_en datetime(6),
    temporada_abierta bigint
        generated always as (case when estado = 'ABIERTA' then temporada_id end) virtual,
    constraint uq_fase_abierta unique (temporada_abierta),
    constraint ck_fase_fechas check (
        (cierre_fichas_en is null or (abierta_en is not null and cierre_fichas_en > abierta_en))
        and (cerrada_en is null or (abierta_en is not null and cerrada_en >= abierta_en))
    ),
    constraint uq_fase_temporada unique (id, temporada_id),
    unique (temporada_id, numero),
    foreign key (temporada_id) references temporada (id)
) engine = InnoDB default character set utf8mb4 collate utf8mb4_0900_bin;
