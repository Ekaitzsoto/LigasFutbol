package es.ligasfutbol.migrations;

import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.stereotype.Component;

@Component
public class V12__Plantillas_antes_de_grupos extends BaseJavaMigration {

    @Override
    public void migrate(Context contexto) throws Exception {
        var conexion = contexto.getConnection();
        var metadatos = conexion.getMetaData();
        boolean mysql = metadatos.getDatabaseProductName().equals("MySQL");
        String tabla = metadatos.storesUpperCaseIdentifiers() ? "PLANTILLA_FASE" : "plantilla_fase";
        String restriccion = null;
        try (var claves = metadatos.getImportedKeys(conexion.getCatalog(), conexion.getSchema(), tabla)) {
            while (claves.next()) {
                if ("plaza_fase".equalsIgnoreCase(claves.getString("PKTABLE_NAME"))) {
                    restriccion = claves.getString("FK_NAME");
                    break;
                }
            }
        }
        if (restriccion == null) {
            throw new IllegalStateException("No se encontró la clave foránea de plantilla_fase a plaza_fase.");
        }
        String comilla = metadatos.getIdentifierQuoteString();
        try (var sql = conexion.createStatement()) {
            sql.execute("alter table plantilla_fase add column temporada_id bigint");
            sql.execute("""
                    update plantilla_fase
                    set temporada_id = (select f.temporada_id from fase f where f.id = plantilla_fase.fase_id)
                    """);
            sql.execute(mysql ? "alter table plantilla_fase modify temporada_id bigint not null"
                    : "alter table plantilla_fase alter column temporada_id set not null");
            sql.execute("""
                    alter table plantilla_fase add constraint fk_plantilla_inscripcion
                    foreign key (temporada_id, equipo_id) references inscripcion_temporada (temporada_id, equipo_id)
                    """);
            sql.execute("""
                    alter table plantilla_fase add constraint fk_plantilla_fase_temporada
                    foreign key (fase_id, temporada_id) references fase (id, temporada_id)
                    """);
            sql.execute("alter table plantilla_fase drop " + (mysql ? "foreign key " : "constraint ")
                    + comilla + restriccion + comilla);
        }
    }
}
