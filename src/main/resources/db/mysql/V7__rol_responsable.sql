set @restriccion_rol = (
    select constraint_name from information_schema.table_constraints
    where table_schema = database() and table_name = 'usuario_rol_torneo' and constraint_type = 'CHECK'
);
set @eliminar_restriccion_rol = concat('alter table usuario_rol_torneo drop check `', @restriccion_rol, '`');
prepare eliminar_restriccion_rol from @eliminar_restriccion_rol;
execute eliminar_restriccion_rol;
deallocate prepare eliminar_restriccion_rol;

alter table usuario_rol_torneo add constraint ck_usuario_rol_torneo_rol
    check (rol in ('ORGANIZADOR', 'ARBITRO', 'RESPONSABLE'));

insert into usuario_rol_torneo (torneo_id, usuario_id, rol)
select distinct e.torneo_id, r.usuario_id, 'RESPONSABLE'
from representante_equipo r join equipo e on e.id = r.equipo_id;
