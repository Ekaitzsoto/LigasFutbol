package es.ligasfutbol.forms;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

public record FichaEquipoForm(
        String dni,
        String nombre,
        String primerApellido,
        String segundoApellido,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaNacimiento,
        Integer dorsal) {
}
