package es.ligasfutbol.competicion;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Torneo {

    public enum Formato {
        POR_GRUPOS
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String nombre;

    @Column(nullable = false, length = 64)
    private String zonaHoraria;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Formato formato;

    @Column(nullable = false)
    private int minutosReserva;

    @Column(nullable = false)
    private int maximoFichas;

    protected Torneo() {
    }

    public String getNombre() {
        return nombre;
    }
}
