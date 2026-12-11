package es.ligasfutbol.controllers;

import java.time.ZoneId;

import es.ligasfutbol.enums.CriterioDesempate;
import es.ligasfutbol.enums.Formatos;
import es.ligasfutbol.forms.CrearTorneoForm;
import es.ligasfutbol.security.UserDetails;
import es.ligasfutbol.services.DetalleTorneoService;
import es.ligasfutbol.services.TorneoService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

@Controller
class TorneoController extends BaseController {

    @Autowired
    private TorneoService torneoService;

    @Autowired
    private DetalleTorneoService detalleTorneoService;

    @GetMapping("/torneo/{idTorneo:[0-9]+}")
    String detalle(@PathVariable long idTorneo, @RequestParam(required = false) Integer division,
                   @RequestParam(required = false) Integer jornada, Model modelo) {
        var detalle = detalleTorneoService.consultar(idTorneo, division, jornada)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        modelo.addAttribute("detalle", detalle);
        return "torneo/torneo_detalle";
    }

    @InitBinder("torneoForm")
    void configurarFormulario(WebDataBinder binder) {
        binder.setAllowedFields("nombre", "formato", "zonaHoraria", "minutosReserva", "maximoFichas",
                "plazasIntercambio", "divisiones[*].nombre", "divisiones[*].cupo",
                "campos[*].nombre", "campos[*].ubicacion", "desempates[*]");
    }

    @GetMapping("/torneo/nuevo")
    String nuevo(Model modelo) {
        modelo.addAttribute("torneoForm", CrearTorneoForm.inicial());
        return formulario(modelo);
    }

    @PostMapping("/torneo/nuevo")
    String crear(@AuthenticationPrincipal UserDetails cuenta,
                 @Valid @ModelAttribute("torneoForm") CrearTorneoForm torneoForm,
                 BindingResult errores, Model modelo) {
        if (errores.hasErrors()) {
            return formulario(modelo);
        }
        var torneo = torneoService.crear(cuenta.getId(), torneoForm, errores);
        return errores.hasErrors() ? formulario(modelo) : redirect("/organizacion/" + torneo.getId());
    }

    private String formulario(Model modelo) {
        modelo.addAttribute("formatos", Formatos.values());
        modelo.addAttribute("criterios", CriterioDesempate.values());
        modelo.addAttribute("zonasHorarias", ZoneId.getAvailableZoneIds().stream().sorted().toList());
        return "crear_torneo";
    }
}
