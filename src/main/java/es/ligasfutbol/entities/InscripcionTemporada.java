package es.ligasfutbol.entities;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class InscripcionTemporada {

    @EmbeddedId
    private Clave id;

    @MapsId("temporadaId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "temporada_id")
    private Temporada temporada;

    @MapsId("equipoId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "equipo_id")
    private Equipo equipo;

    @Column(nullable = false)
    private Long torneoId;

    @Embeddable
    @Getter
    @Setter
    @EqualsAndHashCode
    public static class Clave implements Serializable {
        private Long temporadaId;
        private Long equipoId;
    }
}
