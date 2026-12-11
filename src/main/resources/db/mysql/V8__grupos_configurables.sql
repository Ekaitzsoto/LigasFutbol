set @restriccion_grupo = (
    select tc.constraint_name
    from information_schema.table_constraints tc
    join information_schema.check_constraints cc
        on cc.constraint_schema = tc.constraint_schema and cc.constraint_name = tc.constraint_name
    where tc.table_schema = database() and tc.table_name = 'unidad_fase'
        and upper(cc.check_clause) like '%GRUPO%' and upper(cc.check_clause) not like '%DIVISION_ID%'
);
set @eliminar_restriccion_grupo = concat('alter table unidad_fase drop check `', @restriccion_grupo, '`');
prepare eliminar_restriccion_grupo from @eliminar_restriccion_grupo;
execute eliminar_restriccion_grupo;
deallocate prepare eliminar_restriccion_grupo;

alter table unidad_fase
    modify column grupo varchar(16),
    add constraint ck_unidad_fase_grupo check (trim(grupo) <> '');
