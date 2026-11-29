package es.ligasfutbol.controllers;

import es.ligasfutbol.entities.UsuarioRolTorneo.Rol;
import es.ligasfutbol.security.CuentaAutenticada;
import es.ligasfutbol.services.AccesoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
class AccesoController {

    @Autowired
    private AccesoService accesoService;

    @GetMapping("/login")
    String login(@AuthenticationPrincipal CuentaAutenticada cuenta) {
        return cuenta == null ? "login" : "redirect:/mi-area";
    }

    @GetMapping("/mi-area")
    String area(@AuthenticationPrincipal CuentaAutenticada cuenta, Model modelo) {
        modelo.addAttribute("accesos", accesoService.listarAccesos(cuenta.getId()));
        return "mi-area";
    }

    @GetMapping("/privado/organizacion/{torneoId}")
    String organizacion(@AuthenticationPrincipal CuentaAutenticada cuenta, @PathVariable long torneoId, Model modelo) {
        return vistaPrivada(accesoService.accesoTorneo(cuenta.getId(), torneoId, Rol.ORGANIZADOR), modelo);
    }

    @GetMapping("/privado/arbitraje/{torneoId}")
    String arbitraje(@AuthenticationPrincipal CuentaAutenticada cuenta, @PathVariable long torneoId, Model modelo) {
        return vistaPrivada(accesoService.accesoTorneo(cuenta.getId(), torneoId, Rol.ARBITRO), modelo);
    }

    @GetMapping("/privado/equipos/{equipoId}")
    String equipo(@AuthenticationPrincipal CuentaAutenticada cuenta, @PathVariable long equipoId, Model modelo) {
        return vistaPrivada(accesoService.accesoEquipo(cuenta.getId(), equipoId), modelo);
    }

    private String vistaPrivada(AccesoService.Acceso acceso, Model modelo) {
        modelo.addAttribute("acceso", acceso);
        return "area-privada";
    }
}
