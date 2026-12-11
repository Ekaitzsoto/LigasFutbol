package es.ligasfutbol.forms;

import java.time.LocalDate;
import java.time.LocalTime;

import org.springframework.format.annotation.DateTimeFormat;

public record ProgramarPartidoForm(
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
        @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime hora,
        Long campoId,
        Long arbitroId) {
}
