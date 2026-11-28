package es.ligasfutbol.web;

import es.ligasfutbol.competicion.TorneoRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
class InicioController {

    private final TorneoRepository torneos;

    InicioController(TorneoRepository torneos) {
        this.torneos = torneos;
    }

    @GetMapping("/")
    String inicio(Model modelo) {
        modelo.addAttribute("torneos", torneos.findAllByOrderByNombreAscIdAsc());
        return "inicio";
    }
}
