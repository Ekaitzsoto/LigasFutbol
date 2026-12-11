package es.ligasfutbol.controllers;

import es.ligasfutbol.enums.Rol;
import es.ligasfutbol.security.UserDetails;
import es.ligasfutbol.services.AccesoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
class AccesoController extends BaseController{

    @Autowired
    private AccesoService accesoService;

    @GetMapping("/login")
    String login(@AuthenticationPrincipal UserDetails cuenta) {
        return cuenta == null ? "login" : redirect("/mi-area");
    }

    @GetMapping("/mi-area")
    String area(@AuthenticationPrincipal UserDetails cuenta, Model modelo) {
        modelo.addAttribute("accesos", accesoService.listarAccesos(cuenta.getId()));
        modelo.addAttribute("puedeCrearTorneo", cuenta.getAuthorities().stream()
                .anyMatch(permiso -> permiso.getAuthority().equals(UserDetails.PERMISO_CREAR_TORNEO)));
        return "mi_area";
    }

    @GetMapping("/arbitraje/{torneoId}")
    String arbitraje(@AuthenticationPrincipal UserDetails cuenta, @PathVariable long torneoId, Model modelo) {
        return vistaPrivada(accesoService.accesoTorneo(cuenta.getId(), torneoId, Rol.ARBITRO), modelo);
    }

    @GetMapping("/equipos/{equipoId}")
    String equipo(@AuthenticationPrincipal UserDetails cuenta, @PathVariable long equipoId, Model modelo) {
        return vistaPrivada(accesoService.accesoEquipo(cuenta.getId(), equipoId), modelo);
    }

    private String vistaPrivada(AccesoService.Acceso acceso, Model modelo) {
        modelo.addAttribute("acceso", acceso);
        return "area_privada";
    }
}
