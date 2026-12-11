package es.ligasfutbol.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Immutable;

@Entity
@Getter
@Setter
@Immutable
public class Acta {

    @Id
    private Long partidoId;

    private Long faseId;
    private Long localId;
    private Long visitanteId;
    private int golesLocal;
    private int golesVisitante;

    protected Acta() {
    }
}
