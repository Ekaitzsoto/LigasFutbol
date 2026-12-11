package es.ligasfutbol.entities;

import java.time.Instant;

import es.ligasfutbol.enums.Rol;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class AsignacionArbitral {

    @Id
    private Long partidoId;

    @Column(nullable = false)
    private Long torneoId;

    @Column(nullable = false)
    private Long arbitroId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Rol rol = Rol.ARBITRO;

    @Column(nullable = false)
    private Long asignadoPor;

    @Column(nullable = false)
    private Instant asignadoEn;
}
