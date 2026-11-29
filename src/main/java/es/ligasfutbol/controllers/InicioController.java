package es.ligasfutbol.controllers;

import es.ligasfutbol.services.TorneoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
class InicioController {

    @Autowired
    private TorneoService torneoService;

    @GetMapping("/")
    String inicio(Model modelo) {
        modelo.addAttribute("torneos", torneoService.listarTorneos());
        return "inicio";
    }
}
