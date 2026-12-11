package es.ligasfutbol.entities;

import java.io.Serializable;

import jakarta.persistence.Embeddable;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Immutable;
import org.hibernate.annotations.Subselect;

@Entity
@Getter
@Setter
@Immutable
@Subselect("""
        select b.*, c.posicion as posicion_cierre
        from balance_equipo_fase b
        left join clasificacion_cierre c on c.unidad_id = b.unidad_id and c.equipo_id = b.equipo_id
        """)
public class BalanceEquipoFase {

    @EmbeddedId
    private Clave id;

    private long unidadId;
    private long partidos;
    private long ganados;
    private long empatados;
    private long perdidos;
    private long golesFavor;
    private long golesContra;
    private long diferenciaGoles;
    private long puntos;
    private long pesoTarjetas;
    private Integer posicionCierre;

    @Embeddable
    @Getter
    @Setter
    @EqualsAndHashCode
    public static class Clave implements Serializable {
        private Long faseId;
        private Long equipoId;
    }
}
