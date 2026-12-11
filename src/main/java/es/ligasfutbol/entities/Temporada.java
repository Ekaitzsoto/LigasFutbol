package es.ligasfutbol.entities;

import java.util.HashMap;
import java.util.Map;

import es.ligasfutbol.enums.CriterioDesempate;
import es.ligasfutbol.enums.EstadoTemporada;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapKeyColumn;
import jakarta.persistence.MapKeyEnumerated;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class Temporada {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "torneo_id", nullable = false)
    private Torneo torneo;

    @Column(nullable = false)
    @Setter(AccessLevel.NONE)
    private int numero;

    @Column(nullable = false, length = 120)
    @Setter(AccessLevel.NONE)
    private String nombre;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoTemporada estado;

    @Column(nullable = false)
    private int minutosReserva;

    @Column(nullable = false)
    private int maximoFichas;

    @ElementCollection
    @CollectionTable(name = "desempate_temporada", joinColumns = @JoinColumn(name = "temporada_id"))
    @MapKeyEnumerated(EnumType.STRING)
    @MapKeyColumn(name = "criterio", length = 30)
    @Column(name = "prioridad", nullable = false)
    private Map<CriterioDesempate, Integer> desempates = new HashMap<>();

    @ElementCollection
    @CollectionTable(name = "intercambio_divisiones", joinColumns = @JoinColumn(name = "temporada_id"))
    @MapKeyColumn(name = "nivel_superior")
    private Map<Integer, IntercambioDivisiones> intercambios = new HashMap<>();

    protected Temporada() {
    }

    public Temporada(Torneo torneo, int numero) {
        this.torneo = torneo;
        this.numero = numero;
        this.nombre = getNombre();
    }

    public String getNombre() {
        return "Temporada " + numero;
    }
}
