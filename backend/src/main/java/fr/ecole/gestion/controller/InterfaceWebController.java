package fr.ecole.gestion.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class InterfaceWebController {

    @GetMapping({"/eleves", "/eleves/{segment}"})
    public String pagesAngular() {
        return "forward:/index.html";
    }
}
