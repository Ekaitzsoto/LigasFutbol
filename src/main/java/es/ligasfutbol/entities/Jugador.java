package es.ligasfutbol.entities;

import java.time.LocalDate;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class Jugador {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 20)
    private String dni;

    @Column(nullable = false, length = 160)
    private String nombre;

    @Column(length = 160)
    private String primerApellido;

    @Column(length = 160)
    private String segundoApellido;

    private LocalDate fechaNacimiento;

    public String getNombreCompleto() {
        return Stream.of(nombre, primerApellido, segundoApellido)
                .filter(Objects::nonNull)
                .collect(Collectors.joining(" "));
    }
}
