create table usuario (
    id bigint auto_increment primary key,
    nombre varchar(120) not null check (trim(nombre) <> ''),
    correo varchar(254) not null unique check (correo = lower(trim(correo)) and correo <> ''),
    clave_hash varchar(255) not null check (trim(clave_hash) <> ''),
    activo boolean not null default true
) engine = InnoDB default character set utf8mb4 collate utf8mb4_0900_bin;

create table usuario_rol_torneo (
    torneo_id bigint not null,
    usuario_id bigint not null,
    rol varchar(20) not null check (rol in ('ORGANIZADOR', 'ARBITRO')),
    primary key (torneo_id, usuario_id, rol),
    foreign key (torneo_id) references torneo (id),
    foreign key (usuario_id) references usuario (id)
) engine = InnoDB default character set utf8mb4 collate utf8mb4_0900_bin;

create table equipo (
    id bigint auto_increment primary key,
    torneo_id bigint not null,
    nombre varchar(120) not null check (trim(nombre) <> ''),
    unique (id, torneo_id),
    foreign key (torneo_id) references torneo (id)
) engine = InnoDB default character set utf8mb4 collate utf8mb4_0900_bin;

create table representante_equipo (
    equipo_id bigint primary key,
    usuario_id bigint not null,
    foreign key (equipo_id) references equipo (id),
    foreign key (usuario_id) references usuario (id)
) engine = InnoDB default character set utf8mb4 collate utf8mb4_0900_bin;

create table jugador (
    id bigint auto_increment primary key,
    nombre varchar(160) not null check (trim(nombre) <> '')
) engine = InnoDB default character set utf8mb4 collate utf8mb4_0900_bin;

create table inscripcion_temporada (
    temporada_id bigint not null,
    equipo_id bigint not null,
    torneo_id bigint not null,
    primary key (temporada_id, equipo_id),
    foreign key (temporada_id, torneo_id) references temporada (id, torneo_id),
    foreign key (equipo_id, torneo_id) references equipo (id, torneo_id)
) engine = InnoDB default character set utf8mb4 collate utf8mb4_0900_bin;

create table division_temporada (
    id bigint auto_increment primary key,
    temporada_id bigint not null,
    nivel integer not null check (nivel > 0),
    nombre varchar(120) not null check (trim(nombre) <> ''),
    cupo integer not null check (cupo > 0),
    unique (id, temporada_id),
    unique (temporada_id, nivel),
    foreign key (temporada_id) references temporada (id)
) engine = InnoDB default character set utf8mb4 collate utf8mb4_0900_bin;

-- Un solo cupo fija ambos movimientos ordinarios entre dos niveles contiguos.
create table intercambio_divisiones (
    temporada_id bigint not null,
    nivel_superior integer not null,
    nivel_inferior integer not null,
    plazas integer not null check (plazas >= 0),
    primary key (temporada_id, nivel_superior),
    foreign key (temporada_id, nivel_superior) references division_temporada (temporada_id, nivel),
    foreign key (temporada_id, nivel_inferior) references division_temporada (temporada_id, nivel),
    check (nivel_inferior = nivel_superior + 1)
) engine = InnoDB default character set utf8mb4 collate utf8mb4_0900_bin;

create table unidad_fase (
    id bigint auto_increment primary key,
    fase_id bigint not null,
    temporada_id bigint not null,
    division_id bigint,
    grupo char(1) check (grupo in ('A', 'B', 'C')),
    unique (id, fase_id, temporada_id),
    unique (id, fase_id),
    unique (fase_id, division_id),
    unique (fase_id, grupo),
    foreign key (fase_id, temporada_id) references fase (id, temporada_id),
    foreign key (division_id, temporada_id) references division_temporada (id, temporada_id),
    check ((division_id is null and grupo is not null) or (division_id is not null and grupo is null))
) engine = InnoDB default character set utf8mb4 collate utf8mb4_0900_bin;

-- Una plaza de descanso reserva un puesto en los cruces, sin identidad de equipo.
create table plaza_fase (
    unidad_id bigint not null,
    numero integer not null check (numero > 0),
    fase_id bigint not null,
    temporada_id bigint not null,
    equipo_id bigint,
    tipo varchar(10) not null check (tipo in ('EQUIPO', 'DESCANSO')),
    primary key (unidad_id, numero),
    unique (unidad_id, numero, tipo),
    unique (fase_id, equipo_id),
    unique (unidad_id, fase_id, equipo_id),
    foreign key (unidad_id, fase_id, temporada_id) references unidad_fase (id, fase_id, temporada_id),
    foreign key (temporada_id, equipo_id) references inscripcion_temporada (temporada_id, equipo_id),
    check ((tipo = 'EQUIPO' and equipo_id is not null) or (tipo = 'DESCANSO' and equipo_id is null))
) engine = InnoDB default character set utf8mb4 collate utf8mb4_0900_bin;

create table criterio_desempate (
    codigo varchar(30) primary key,
    prioridad_predeterminada integer not null unique check (prioridad_predeterminada > 0)
) engine = InnoDB default character set utf8mb4 collate utf8mb4_0900_bin;

insert into criterio_desempate (codigo, prioridad_predeterminada) values
    ('ENFRENTAMIENTO_DIRECTO', 1),
    ('DIFERENCIA_GOLES', 2),
    ('GOLES_A_FAVOR', 3),
    ('GOLES_EN_CONTRA', 4),
    ('TARJETAS', 5);

create table desempate_torneo (
    torneo_id bigint not null,
    criterio varchar(30) not null,
    prioridad integer not null check (prioridad > 0),
    primary key (torneo_id, criterio),
    unique (torneo_id, prioridad),
    foreign key (torneo_id) references torneo (id),
    foreign key (criterio) references criterio_desempate (codigo)
) engine = InnoDB default character set utf8mb4 collate utf8mb4_0900_bin;

create table desempate_temporada (
    temporada_id bigint not null,
    criterio varchar(30) not null,
    prioridad integer not null check (prioridad > 0),
    primary key (temporada_id, criterio),
    unique (temporada_id, prioridad),
    foreign key (temporada_id) references temporada (id),
    foreign key (criterio) references criterio_desempate (codigo)
) engine = InnoDB default character set utf8mb4 collate utf8mb4_0900_bin;

create table lista_espera (
    id bigint auto_increment primary key,
    torneo_id bigint not null,
    equipo_id bigint not null,
    inscrito_en datetime(6) not null default current_timestamp(6),
    salida_en datetime(6),
    equipo_en_espera bigint
        generated always as (case when salida_en is null then equipo_id end) virtual,
    constraint uq_entrada_espera_vigente unique (equipo_en_espera),
    unique (id, torneo_id, equipo_id),
    foreign key (equipo_id, torneo_id) references equipo (id, torneo_id),
    check (salida_en is null or salida_en >= inscrito_en),
    index ix_lista_espera_antiguedad (torneo_id, inscrito_en, id)
) engine = InnoDB default character set utf8mb4 collate utf8mb4_0900_bin;

create table comunicado (
    id bigint auto_increment primary key,
    torneo_id bigint not null,
    autor_id bigint not null,
    titulo varchar(180) not null check (trim(titulo) <> ''),
    contenido text not null check (trim(contenido) <> ''),
    publicado_en datetime(6) not null default current_timestamp(6),
    foreign key (torneo_id) references torneo (id),
    foreign key (autor_id) references usuario (id),
    index ix_comunicado_publicacion (torneo_id, publicado_en)
) engine = InnoDB default character set utf8mb4 collate utf8mb4_0900_bin;
