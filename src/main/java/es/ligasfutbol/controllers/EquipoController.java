package es.ligasfutbol.controllers;

import es.ligasfutbol.forms.FichaEquipoForm;
import es.ligasfutbol.security.UserDetails;
import es.ligasfutbol.services.EquipoService;
import es.ligasfutbol.services.OrganizacionTorneoService.CambioNoPermitido;
import org.springframework.beans.factory.annotation.Autowired;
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
@RequestMapping("/equipos/{equipoId}")
class EquipoController extends BaseController {

    @Autowired
    private EquipoService equipoService;

    @GetMapping
    String ver(@AuthenticationPrincipal UserDetails cuenta, @PathVariable long equipoId,
               @RequestParam(defaultValue = "proximos") String vista, Model modelo) {
        modelo.addAttribute("panel", equipoService.consultar(cuenta.getId(), equipoId));
        modelo.addAttribute("rutaEquipo", "/equipos/" + equipoId);
        modelo.addAttribute("vista", switch (vista) {
            case "jugados", "fichas", "capitan" -> vista;
            default -> "proximos";
        });
        return "equipo/equipo";
    }

    @PostMapping("/fichas")
    String guardarFicha(@AuthenticationPrincipal UserDetails cuenta, @PathVariable long equipoId,
                        @RequestParam long faseId, @RequestParam(required = false) Long jugadorId,
                        @ModelAttribute FichaEquipoForm formulario, BindingResult errores,
                        RedirectAttributes atributos) {
        if (errores.hasErrors()) {
            atributos.addFlashAttribute("errorPanel", "Comprueba la fecha de nacimiento y el dorsal.");
            atributos.addAttribute("vista", "fichas");
            return redirect("/equipos/" + equipoId);
        }
        return cambiar(equipoId, "fichas", atributos, "Ficha guardada.",
                () -> equipoService.guardarFicha(cuenta.getId(), equipoId, faseId, jugadorId, formulario));
    }

    @PostMapping("/fichas/{jugadorId}/eliminar")
    String eliminarFicha(@AuthenticationPrincipal UserDetails cuenta, @PathVariable long equipoId,
                         @PathVariable long jugadorId, @RequestParam long faseId, RedirectAttributes atributos) {
        return cambiar(equipoId, "fichas", atributos, "Ficha eliminada.",
                () -> equipoService.eliminarFicha(cuenta.getId(), equipoId, faseId, jugadorId));
    }

    @PostMapping("/capitan")
    String guardarCapitan(@AuthenticationPrincipal UserDetails cuenta, @PathVariable long equipoId,
                         @RequestParam long faseId, @RequestParam long jugadorId, RedirectAttributes atributos) {
        return cambiar(equipoId, "capitan", atributos, "Capitán guardado.",
                () -> equipoService.guardarCapitan(cuenta.getId(), equipoId, faseId, jugadorId));
    }

    private String cambiar(long equipoId, String vista, RedirectAttributes atributos, String mensaje, Runnable cambio) {
        try {
            cambio.run();
            atributos.addFlashAttribute("confirmacion", mensaje);
        } catch (CambioNoPermitido error) {
            atributos.addFlashAttribute("errorPanel", error.getMessage());
        }
        atributos.addAttribute("vista", vista);
        return redirect("/equipos/" + equipoId);
    }
}
