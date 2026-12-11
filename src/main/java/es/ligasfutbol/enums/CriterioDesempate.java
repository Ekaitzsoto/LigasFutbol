package es.ligasfutbol.enums;

import lombok.Getter;

@Getter
public enum CriterioDesempate {
    ENFRENTAMIENTO_DIRECTO("Enfrentamiento directo"),
    DIFERENCIA_GOLES("Diferencia de goles"),
    GOLES_A_FAVOR("Goles a favor"),
    GOLES_EN_CONTRA("Goles en contra"),
    TARJETAS("Menor puntuación por tarjetas");

    private final String etiqueta;

    CriterioDesempate(String etiqueta) {
        this.etiqueta = etiqueta;
    }
}
