package es.ligasfutbol.entities;

import es.ligasfutbol.enums.TipoPlaza;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.Setter;

@Embeddable
@Getter
@Setter
public class PlazaFase {

    @Column(nullable = false)
    private Long faseId;

    @Column(nullable = false)
    private Long temporadaId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "equipo_id")
    private Equipo equipo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private TipoPlaza tipo;
}
