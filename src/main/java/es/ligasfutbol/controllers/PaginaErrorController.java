package es.ligasfutbol.controllers;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
class PaginaErrorController implements ErrorController {

    @RequestMapping("/error")
    String error(HttpServletRequest peticion, HttpServletResponse respuesta, Model modelo) {
        var estado = peticion.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);
        int codigo = estado instanceof Integer valor ? valor : HttpStatus.NOT_FOUND.value();
        respuesta.setStatus(codigo);
        modelo.addAttribute("codigo", codigo);
        return "errors/error";
    }
}
