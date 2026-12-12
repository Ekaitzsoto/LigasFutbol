alter table fase drop constraint ck_fase_fechas;

alter table fase add constraint ck_fase_fechas check (
    (cierre_fichas_en is null or abierta_en is null or cierre_fichas_en >= abierta_en)
    and (cerrada_en is null or (abierta_en is not null and cerrada_en >= abierta_en))
);

update fase
set estado = 'EN_PREPARACION', abierta_en = null
where estado = 'ABIERTA' and cierre_fichas_en > current_timestamp(6);
