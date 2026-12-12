package es.ligasfutbol.entities;

import java.io.Serializable;
import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
public class PlantillaFase {

    @EmbeddedId
    private Clave id;

    @Column(nullable = false)
    private Long temporadaId;

    private Long capitanId;

    @Column(nullable = false, length = 20)
    private String estado = "EN_PREPARACION";

    private Instant confirmadaEn;
    private Long confirmadaPor;

    public void volverAPreparacion() {
        estado = "EN_PREPARACION";
        confirmadaEn = null;
        confirmadaPor = null;
    }

    @Embeddable
    @Getter
    @EqualsAndHashCode
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Clave implements Serializable {
        private Long faseId;
        private Long equipoId;
    }
}
