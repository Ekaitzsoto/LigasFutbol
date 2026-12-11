package es.ligasfutbol.enums;

import lombok.Getter;

@Getter
public enum EstadoTorneo {
    CREADO("inscripciones"),
    INSCRIPCIONES_ABIERTAS("inscripciones"),
    CONFIGURANDO_GRUPOS("grupos"),
    CONFIGURANDO_CALENDARIO("calendario"),
    EN_CURSO("en_curso");

    private final String pestana;

    EstadoTorneo(String pestana) {
        this.pestana = pestana;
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
