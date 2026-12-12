insert into torneo (id, nombre, zona_horaria, formato, minutos_reserva, maximo_fichas)
values (1, 'Torneo de prueba', 'Europe/Madrid', 'POR_GRUPOS', 55, 20);

insert into usuario (id, nombre, correo, clave_hash) values
    (1, 'Organización', 'organizacion@example.test', 'hash-de-prueba'),
    (2, 'Árbitro', 'arbitro@example.test', 'hash-de-prueba'),
    (3, 'Responsable', 'responsable@example.test', 'hash-de-prueba'),
    (4, 'Cuenta inactiva', 'inactivo@example.test', 'hash-de-prueba');
update usuario set activo = false where id = 4;
insert into usuario_rol_torneo values (1, 1, 'ORGANIZADOR'), (1, 2, 'ARBITRO'), (1, 3, 'RESPONSABLE');

insert into temporada (id, torneo_id, numero, nombre, estado, minutos_reserva, maximo_fichas) values
    (10, 1, 1, 'Edición histórica', 'TERMINADA', 55, 20),
    (11, 1, 2, 'Edición de prueba', 'ACTIVA', 55, 20);
insert into fase (id, temporada_id, numero, estado) values
    (101, 11, 1, 'ABIERTA'), (102, 11, 2, 'EN_PREPARACION');
insert into division_temporada (id, temporada_id, nivel, nombre, cupo) values
    (100, 11, 1, 'Primera', 6);
insert into unidad_fase (id, fase_id, temporada_id, division_id) values
    (201, 101, 11, 100), (202, 102, 11, 100);
insert into equipo (id, torneo_id, nombre) values
    (10, 1, 'A'), (20, 1, 'B'), (30, 1, 'C'), (40, 1, 'D'), (50, 1, 'Lista de espera');
insert into representante_equipo (equipo_id, usuario_id) values (10, 3);
insert into inscripcion_temporada values (11, 10, 1), (11, 20, 1), (11, 30, 1), (11, 40, 1), (11, 50, 1);
insert into plaza_fase (unidad_id, numero, fase_id, temporada_id, equipo_id, tipo) values
    (201, 1, 101, 11, 10, 'EQUIPO'), (201, 2, 101, 11, 20, 'EQUIPO'),
    (201, 3, 101, 11, 30, 'EQUIPO'), (201, 4, 101, 11, 40, 'EQUIPO'),
    (201, 5, 101, 11, null, 'DESCANSO'), (201, 6, 101, 11, null, 'DESCANSO'),
    (202, 1, 102, 11, 10, 'EQUIPO'), (202, 2, 102, 11, 40, 'EQUIPO'),
    (202, 3, 102, 11, 50, 'EQUIPO');

insert into jugador (nombre) values ('Ana'), ('Bea'), ('Carlos'), ('Diego');
insert into plantilla_fase (fase_id, equipo_id, temporada_id) values
    (101, 10, 11), (101, 20, 11), (101, 30, 11), (101, 40, 11), (102, 10, 11), (102, 40, 11);
insert into ficha_plantilla (fase_id, jugador_id, equipo_id, dorsal) values
    (101, 1, 10, 1), (101, 2, 10, 2), (101, 3, 20, 3), (101, 4, 30, 4),
    (102, 1, 40, 1), (102, 2, 10, 2);
update plantilla_fase set capitan_id = 2, estado = 'PENDIENTE' where fase_id = 101 and equipo_id = 10;

insert into campo (id, nombre) values (1, 'Campo 1'), (2, 'Campo sin habilitar');
insert into campo_temporada values (11, 1);
insert into jornada (id, fase_id, numero, fecha) values
    (301, 101, 1, date '2026-11-01'),
    (302, 101, 2, date '2026-11-08'),
    (303, 101, 3, date '2026-11-15'),
    (304, 101, 4, date '2026-11-22'),
    (305, 102, 1, date '2026-11-29');
insert into partido (id, torneo_id, temporada_id, fase_id, jornada_id, unidad_id, local_id, visitante_id,
    equipo_menor_id, equipo_mayor_id)
values
    (401, 1, 11, 101, 301, 201, 10, 20, 10, 20),
    (402, 1, 11, 101, 302, 201, 30, 10, 10, 30),
    (403, 1, 11, 101, 303, 201, 40, 30, 30, 40),
    (404, 1, 11, 102, 305, 202, 40, 10, 10, 40);
insert into descanso_jornada (jornada_id, fase_id, unidad_id, equipo_id, plaza_descanso)
values (304, 101, 201, 10, 5);
