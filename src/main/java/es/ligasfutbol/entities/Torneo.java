package es.ligasfutbol.entities;

import java.util.HashMap;
import java.util.Map;

import es.ligasfutbol.enums.CriterioDesempate;
import es.ligasfutbol.enums.EstadoTorneo;
import es.ligasfutbol.enums.Formatos;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapKeyColumn;
import jakarta.persistence.MapKeyEnumerated;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class Torneo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String nombre;

    @Column(nullable = false, length = 64)
    private String zonaHoraria;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Formatos formato;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private EstadoTorneo estado = EstadoTorneo.CREADO;

    @Column(nullable = false)
    private int minutosReserva;

    @Column(nullable = false)
    private int maximoFichas;

    @ElementCollection
    @CollectionTable(name = "desempate_torneo", joinColumns = @JoinColumn(name = "torneo_id"))
    @MapKeyEnumerated(EnumType.STRING)
    @MapKeyColumn(name = "criterio", length = 30)
    @Column(name = "prioridad", nullable = false)
    private Map<CriterioDesempate, Integer> desempates = new HashMap<>();

    public Torneo() {
    }
}
