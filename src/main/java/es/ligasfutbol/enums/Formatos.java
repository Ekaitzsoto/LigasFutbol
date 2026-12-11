package es.ligasfutbol.enums;

import lombok.Getter;

@Getter
public enum Formatos {
    POR_GRUPOS("Por grupos");

    private final String etiqueta;

    Formatos(String etiqueta) {
        this.etiqueta = etiqueta;
    }
}
