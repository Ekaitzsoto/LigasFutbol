package es.ligasfutbol.entities;

import java.time.Instant;
import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.DynamicUpdate;

@Entity
@Getter
@Setter
@DynamicUpdate
public class Partido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long torneoId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "temporada_id", nullable = false)
    private Temporada temporada;

    @Column(nullable = false)
    private Long faseId;

    @Column(nullable = false)
    private Long jornadaId;

    @Column(nullable = false)
    private Long unidadId;

    @Column(nullable = false)
    private Long localId;

    @Column(nullable = false)
    private Long visitanteId;

    @Column(nullable = false)
    private Long equipoMenorId;

    @Column(nullable = false)
    private Long equipoMayorId;

    private Long campoId;

    private LocalDate fechaPrevista;

    private Instant inicioPrevisto;

    private Instant finReserva;

    private Instant disputadoEn;

    public Partido() {
    }

    public boolean estaDisputado() {
        return disputadoEn != null;
    }

    public void actualizarProgramacion(long campoId, Instant inicioPrevisto, Instant finReserva) {
        this.campoId = campoId;
        this.inicioPrevisto = inicioPrevisto;
        this.finReserva = finReserva;
    }
}
