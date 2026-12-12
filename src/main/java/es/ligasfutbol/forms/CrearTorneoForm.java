package es.ligasfutbol.forms;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import es.ligasfutbol.enums.CriterioDesempate;
import es.ligasfutbol.enums.Formatos;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CrearTorneoForm {

    @NotBlank @Size(max = 120)
    private String nombre;

    @NotNull(message = "Selecciona un formato.")
    private Formatos formato;

    @NotBlank @Size(max = 64)
    private String zonaHoraria = "Europe/Madrid";

    @NotNull @Min(1)
    private Integer minutosReserva = 55;

    @NotNull @Min(1) @Max(99)
    private Integer maximoFichas;

    @NotNull @Min(value = 1, message = "Indica al menos una plaza de ascenso y descenso.")
    private Integer plazasIntercambio = 3;

    @NotEmpty @Valid
    private List<@NotNull Division> divisiones = new ArrayList<>();

    @Size(max = 5, message = "Selecciona los cinco criterios de desempate.")
    private List<@NotNull(message = "Selecciona un criterio para cada prioridad.") CriterioDesempate> desempates =
            new ArrayList<>(Collections.nCopies(CriterioDesempate.values().length, null));

    @NotEmpty @Valid
    private List<@NotNull Campo> campos = new ArrayList<>();

    public static CrearTorneoForm inicial() {
        var formulario = new CrearTorneoForm();
        formulario.formato = Formatos.POR_GRUPOS;
        formulario.divisiones.addAll(List.of(new Division("Primera división"),
                new Division("Segunda división"), new Division("Tercera división")));
        formulario.desempates = new ArrayList<>(List.of(CriterioDesempate.values()));
        formulario.campos.add(new Campo());
        return formulario;
    }

    @Getter
    @Setter
    public static class Division {

        @NotBlank @Size(max = 120)
        private String nombre;

        @NotNull @Min(1)
        private Integer cupo = 10;

        public Division() {
        }

        private Division(String nombre) {
            this.nombre = nombre;
        }
    }

    @Getter
    @Setter
    public static class Campo {

        @NotBlank @Size(max = 160)
        private String nombre;

        @Size(max = 255)
        private String ubicacion;
    }
}
