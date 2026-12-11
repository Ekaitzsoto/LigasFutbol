package es.ligasfutbol.controllers;

import java.time.LocalDate;

import es.ligasfutbol.forms.AltaUsuarioForm;
import es.ligasfutbol.forms.ProgramarPartidoForm;
import es.ligasfutbol.security.UserDetails;
import es.ligasfutbol.services.CalendarioTorneoService;
import es.ligasfutbol.services.OrganizacionTorneoService;
import es.ligasfutbol.services.OrganizacionTorneoService.CambioNoPermitido;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/organizacion/{torneoId}")
class OrganizacionTorneoController extends BaseController{

    @Autowired
    private OrganizacionTorneoService organizacionTorneoService;

    @Autowired
    private CalendarioTorneoService calendarioTorneoService;

    @GetMapping
    String panel(@AuthenticationPrincipal UserDetails cuenta, @PathVariable long torneoId, Model modelo) {
        var panel = organizacionTorneoService.consultar(cuenta.getId(), torneoId);
        modelo.addAttribute("panel", panel);
        if (panel.getEstado().isCalendarioDisponible() && !panel.getGrupos().isEmpty()) {
            modelo.addAttribute("calendario", calendarioTorneoService.consultar(cuenta.getId(), torneoId));
        }
        return "organizacion/organizacion_torneo";
    }

    @PostMapping("/equipos")
    String anadirEquipo(@AuthenticationPrincipal UserDetails cuenta, @PathVariable long torneoId,
                        @RequestParam(defaultValue = "") String nombre,
                        @RequestParam(defaultValue = "") String nombreCuenta,
                        @RequestParam(defaultValue = "") String correo,
                        @RequestParam(defaultValue = "") String clave,
                        @RequestParam(defaultValue = "") String confirmarClave, RedirectAttributes atributos) {
        try {
            organizacionTorneoService.anadirEquipo(cuenta.getId(), torneoId, nombre,
                    new AltaUsuarioForm(nombreCuenta, correo, clave, confirmarClave));
            atributos.addFlashAttribute("confirmacion", "Equipo inscrito.");
        } catch (CambioNoPermitido error) {
            atributos.addFlashAttribute("errorPanel", error.getMessage());
            atributos.addFlashAttribute("nombreEquipo", nombre);
        }
        return redirect("/organizacion/" + torneoId);
    }

    @PostMapping("/arbitros")
    String anadirArbitro(@AuthenticationPrincipal UserDetails cuenta, @PathVariable long torneoId,
                         @RequestParam(defaultValue = "") String nombreCuenta,
                         @RequestParam(defaultValue = "") String correo,
                         @RequestParam(defaultValue = "") String clave,
                         @RequestParam(defaultValue = "") String confirmarClave,
                         RedirectAttributes atributos) {
        try {
            organizacionTorneoService.anadirArbitro(cuenta.getId(), torneoId,
                    new AltaUsuarioForm(nombreCuenta, correo, clave, confirmarClave));
            atributos.addFlashAttribute("confirmacion", "Árbitro vinculado al torneo.");
        } catch (CambioNoPermitido error) {
            atributos.addFlashAttribute("errorPanel", error.getMessage());
        }
        return redirect("/organizacion/" + torneoId + "#arbitros");
    }

    @PostMapping("/arbitros/{arbitroId}/quitar")
    String quitarArbitro(@AuthenticationPrincipal UserDetails cuenta, @PathVariable long torneoId,
                         @PathVariable long arbitroId, RedirectAttributes atributos) {
        try {
            organizacionTorneoService.quitarArbitro(cuenta.getId(), torneoId, arbitroId);
            atributos.addFlashAttribute("confirmacion", "Árbitro desvinculado y designaciones retiradas.");
        } catch (CambioNoPermitido error) {
            atributos.addFlashAttribute("errorPanel", error.getMessage());
        }
        return redirect("/organizacion/" + torneoId + "#arbitros");
    }

    @PostMapping("/equipos/{equipoId}/eliminar")
    String eliminarEquipo(@AuthenticationPrincipal UserDetails cuenta, @PathVariable long torneoId,
                          @PathVariable long equipoId, RedirectAttributes atributos) {
        try {
            organizacionTorneoService.eliminarEquipo(cuenta.getId(), torneoId, equipoId);
            atributos.addFlashAttribute("confirmacion", "Equipo eliminado.");
        } catch (CambioNoPermitido error) {
            atributos.addFlashAttribute("errorPanel", error.getMessage());
        }
        return redirect("/organizacion/" + torneoId);
    }

    @PostMapping("/inscripciones/cerrar")
    String cerrarInscripciones(@AuthenticationPrincipal UserDetails cuenta, @PathVariable long torneoId,
                              RedirectAttributes atributos) {
        try {
            organizacionTorneoService.cerrarInscripciones(cuenta.getId(), torneoId);
            atributos.addFlashAttribute("confirmacion", "Inscripciones cerradas. Ya puedes generar los grupos.");
        } catch (CambioNoPermitido error) {
            atributos.addFlashAttribute("errorPanel", error.getMessage());
        }
        return redirect("/organizacion/" + torneoId);
    }

    @PostMapping("/grupos")
    String generarGrupos(@AuthenticationPrincipal UserDetails cuenta, @PathVariable long torneoId,
                         RedirectAttributes atributos) {
        try {
            organizacionTorneoService.generarGrupos(cuenta.getId(), torneoId);
            atributos.addFlashAttribute("confirmacion", "Grupos de la primera fase generados.");
        } catch (CambioNoPermitido error) {
            atributos.addFlashAttribute("errorPanel", error.getMessage());
        }
        return redirect("/organizacion/" + torneoId);
    }

    @PostMapping("/calendario/cruces")
    String generarCruces(@AuthenticationPrincipal UserDetails cuenta, @PathVariable long torneoId,
                         RedirectAttributes atributos) {
        try {
            calendarioTorneoService.generarCruces(cuenta.getId(), torneoId);
            atributos.addFlashAttribute("confirmacion", "Cruces generados. Ya puedes programar las jornadas.");
        } catch (CambioNoPermitido error) {
            atributos.addFlashAttribute("errorPanel", error.getMessage());
        }
        return redirect("/organizacion/" + torneoId);
    }

    @PostMapping("/calendario/confirmar")
    String confirmarCalendario(@AuthenticationPrincipal UserDetails cuenta, @PathVariable long torneoId,
                     RedirectAttributes atributos) {
        try {
            calendarioTorneoService.confirmarCalendario(cuenta.getId(), torneoId);
            atributos.addFlashAttribute("confirmacion", "Calendario confirmado. El torneo está en curso.");
        } catch (CambioNoPermitido error) {
            atributos.addFlashAttribute("errorPanel", error.getMessage());
        }
        return redirect("/organizacion/" + torneoId);
    }

    @PostMapping("/calendario/jornadas/{jornadaId}")
    String fecharJornada(@AuthenticationPrincipal UserDetails cuenta, @PathVariable long torneoId,
                         @PathVariable long jornadaId,
                         @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
                         RedirectAttributes atributos) {
        try {
            calendarioTorneoService.fecharJornada(cuenta.getId(), torneoId, jornadaId, fecha);
            atributos.addFlashAttribute("confirmacion", "Fecha de jornada guardada. Todos sus partidos tienen esa fecha.");
        } catch (CambioNoPermitido error) {
            atributos.addFlashAttribute("errorPanel", error.getMessage());
        }
        return redirect("/organizacion/" + torneoId + "#jornada-" + jornadaId);
    }

    @PostMapping("/calendario/partidos/{partidoId}")
    String programarPartido(@AuthenticationPrincipal UserDetails cuenta, @PathVariable long torneoId,
                     @PathVariable long partidoId, @ModelAttribute ProgramarPartidoForm formulario,
                     BindingResult errores, RedirectAttributes atributos) {
        if (errores.hasErrors()) {
            atributos.addFlashAttribute("errorPanel", "Comprueba la fecha, la hora, el campo y el árbitro del partido.");
        } else {
            try {
                calendarioTorneoService.programar(cuenta.getId(), torneoId, partidoId, formulario);
                atributos.addFlashAttribute("confirmacion", "Partido guardado.");
            } catch (CambioNoPermitido error) {
                atributos.addFlashAttribute("errorPanel", error.getMessage());
            }
        }
        return redirect("/organizacion/" + torneoId + "#partido-" + partidoId);
    }
}
