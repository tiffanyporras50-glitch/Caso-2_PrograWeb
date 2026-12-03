package com.cine.controllers;

import com.cine.service.FuncionService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class InicioController {

    private final FuncionService funcionService;

    public InicioController(FuncionService funcionService) {
        this.funcionService = funcionService;
    }

    @GetMapping("/")
    public String inicio(Model model) {
        model.addAttribute("proximas", funcionService.proximas(3));
        return "index";
    }
}
