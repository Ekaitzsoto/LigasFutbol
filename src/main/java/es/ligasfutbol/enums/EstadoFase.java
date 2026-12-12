package es.ligasfutbol.enums;

import lombok.Getter;

@Getter
public enum EstadoFase {
    EN_PREPARACION("En preparación"),
    ABIERTA("Abierta"),
    CERRADA("Cerrada");

    private final String etiqueta;

    EstadoFase(String etiqueta) {
        this.etiqueta = etiqueta;
    }
}
