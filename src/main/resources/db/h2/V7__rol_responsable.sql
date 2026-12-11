execute immediate (
    select 'alter table usuario_rol_torneo drop constraint ' || constraint_name
    from information_schema.table_constraints
    where table_schema = 'PUBLIC' and table_name = 'USUARIO_ROL_TORNEO' and constraint_type = 'CHECK'
);

alter table usuario_rol_torneo add constraint ck_usuario_rol_torneo_rol
    check (rol in ('ORGANIZADOR', 'ARBITRO', 'RESPONSABLE'));

insert into usuario_rol_torneo (torneo_id, usuario_id, rol)
select distinct e.torneo_id, r.usuario_id, 'RESPONSABLE'
from representante_equipo r join equipo e on e.id = r.equipo_id;
