alter table usuario add column organizador boolean not null default false;

update usuario
set organizador = true
where id in (select usuario_id from usuario_rol_torneo where rol = 'ORGANIZADOR');
