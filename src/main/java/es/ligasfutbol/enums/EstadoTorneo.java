package es.ligasfutbol.enums;

import lombok.Getter;

@Getter
public enum EstadoTorneo {
    CREADO("inscripciones", "Creado"),
    INSCRIPCIONES_ABIERTAS("inscripciones", "Inscripciones abiertas"),
    CONFIGURANDO_GRUPOS("grupos", "Configurando grupos"),
    CONFIGURANDO_CALENDARIO("calendario", "Configurando calendario"),
    EN_CURSO("en_curso", "En curso");

    private final String pestana;
    private final String etiqueta;

    EstadoTorneo(String pestana, String etiqueta) {
        this.pestana = pestana;
        this.etiqueta = etiqueta;
    }

    public boolean isInscripcionEditable() {
        return this == CREADO || this == INSCRIPCIONES_ABIERTAS;
    }

    public boolean isGruposDisponibles() {
        return !isInscripcionEditable();
    }

    public boolean isCalendarioDisponible() {
        return this == CONFIGURANDO_CALENDARIO || this == EN_CURSO;
    }
}
