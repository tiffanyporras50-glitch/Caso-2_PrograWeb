package com.cine.controllers;

import com.cine.service.FuncionService;
import com.cine.service.PeliculaService;
import com.cine.service.UsuarioService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AdminController {

    private final PeliculaService peliculaService;
    private final FuncionService funcionService;
    private final UsuarioService usuarioService;

    public AdminController(PeliculaService peliculaService, FuncionService funcionService,
                           UsuarioService usuarioService) {
        this.peliculaService = peliculaService;
        this.funcionService = funcionService;
        this.usuarioService = usuarioService;
    }

    @GetMapping("/admin")
    public String panel(Model model) {
        model.addAttribute("totalPeliculas", peliculaService.contar());
        model.addAttribute("totalFunciones", funcionService.contar());
        model.addAttribute("totalUsuarios", usuarioService.contar());
        return "admin/panel";
    }
}
