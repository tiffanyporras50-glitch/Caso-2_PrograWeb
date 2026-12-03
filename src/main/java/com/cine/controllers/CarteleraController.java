package com.cine.controllers;

import com.cine.domain.Funcion;
import com.cine.service.FuncionService;
import com.cine.service.PeliculaService;
import com.cine.service.ReglaNegocioException;
import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/cartelera")
public class CarteleraController {

    private final FuncionService funcionService;
    private final PeliculaService peliculaService;

    public CarteleraController(FuncionService funcionService, PeliculaService peliculaService) {
        this.funcionService = funcionService;
        this.peliculaService = peliculaService;
    }

    @GetMapping
    public String cartelera(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
                            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
                            @RequestParam(required = false) String genero,
                            @RequestParam(required = false) String titulo,
                            Model model) {
        List<Funcion> funciones;
        try {
            funciones = funcionService.buscarCartelera(desde, hasta, genero, titulo);
        } catch (ReglaNegocioException ex) {
            model.addAttribute("error", ex.getMessage());
            funciones = List.of();
        }
        model.addAttribute("funciones", funciones);
        model.addAttribute("disponibles", funcionService.calcularDisponibles(funciones));
        model.addAttribute("generos", peliculaService.listarGeneros());
        model.addAttribute("desde", desde);
        model.addAttribute("hasta", hasta);
        model.addAttribute("genero", genero);
        model.addAttribute("titulo", titulo);
        return "cartelera/lista";
    }

    @GetMapping("/funciones/{id}")
    public String verFuncion(@PathVariable Long id, Model model) {
        Funcion funcion = funcionService.buscarVisible(id);
        model.addAttribute("funcion", funcion);
        model.addAttribute("disponibles", funcionService.entradasDisponibles(funcion));
        return "cartelera/funcion";
    }
}
