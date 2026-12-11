package es.ligasfutbol.controllers;

public class BaseController {
    
    public String redirect(String path){
        return "redirect:"+path;
    }
}
