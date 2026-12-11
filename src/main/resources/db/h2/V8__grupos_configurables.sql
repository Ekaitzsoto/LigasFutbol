execute immediate (
    select 'alter table unidad_fase drop constraint ' || tc.constraint_name
    from information_schema.table_constraints tc
    join information_schema.check_constraints cc
        on cc.constraint_schema = tc.constraint_schema and cc.constraint_name = tc.constraint_name
    where tc.table_schema = 'PUBLIC' and tc.table_name = 'UNIDAD_FASE'
        and upper(cc.check_clause) like '%GRUPO%' and upper(cc.check_clause) not like '%DIVISION_ID%'
);

alter table unidad_fase alter column grupo varchar(16);
alter table unidad_fase add constraint ck_unidad_fase_grupo check (trim(grupo) <> '');
