package es.ligasfutbol.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.Getter;
import lombok.Setter;

@Embeddable
@Getter
@Setter
public class IntercambioDivisiones {

    @Column(name = "nivel_inferior", nullable = false)
    private int nivelInferior;

    @Column(nullable = false)
    private int plazas;

    protected IntercambioDivisiones() {
    }

    public IntercambioDivisiones(int nivelInferior, int plazas) {
        this.nivelInferior = nivelInferior;
        this.plazas = plazas;
    }
}
