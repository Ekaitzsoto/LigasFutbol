package es.ligasfutbol.entities;

import java.util.LinkedHashMap;
import java.util.Map;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapKeyColumn;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class UnidadFase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "fase_id", nullable = false)
    private Fase fase;

    @Column(nullable = false)
    private Long temporadaId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "division_id")
    private DivisionTemporada division;

    @Column(length = 16)
    private String grupo;

    @ElementCollection
    @CollectionTable(name = "plaza_fase", joinColumns = @JoinColumn(name = "unidad_id"))
    @MapKeyColumn(name = "numero")
    private Map<Integer, PlazaFase> plazas = new LinkedHashMap<>();

    public String getNombreCompeticion() {
        if (grupo != null) {
            return "Grupo " + grupo;
        }
        return division == null ? "Equipos" : division.getNombre();
    }
}
