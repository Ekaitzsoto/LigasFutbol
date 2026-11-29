package es.ligasfutbol.entities;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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
public class UsuarioRolTorneo {

    public enum Rol {
        ORGANIZADOR, ARBITRO
    }

    @EmbeddedId
    private Clave id;

    @MapsId("torneoId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "torneo_id")
    private Torneo torneo;

    @MapsId("usuarioId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    protected UsuarioRolTorneo() {
    }

    @Embeddable
    @Getter
    @Setter
    @EqualsAndHashCode
    public static class Clave implements Serializable {

        private Long torneoId;

        private Long usuarioId;

        @Enumerated(EnumType.STRING)
        @Column(nullable = false, length = 20)
        private Rol rol;
    }
}
