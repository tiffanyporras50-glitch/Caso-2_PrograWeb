package com.cine.controllers;

import com.cine.domain.Pelicula;
import com.cine.service.PeliculaService;
import com.cine.service.ReglaNegocioException;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/peliculas")
public class AdminPeliculaController {

    private final PeliculaService peliculaService;

    public AdminPeliculaController(PeliculaService peliculaService) {
        this.peliculaService = peliculaService;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("peliculas", peliculaService.listar());
        return "admin/peliculas/lista";
    }

    @GetMapping("/{id}")
    public String ver(@PathVariable Long id, Model model) {
        model.addAttribute("pelicula", peliculaService.buscarPorId(id));
        return "admin/peliculas/detalle";
    }

    @GetMapping("/nueva")
    public String nueva(Model model) {
        model.addAttribute("pelicula", new Pelicula());
        return "admin/peliculas/form";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("pelicula", peliculaService.buscarPorId(id));
        return "admin/peliculas/form";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute("pelicula") Pelicula pelicula, BindingResult resultado,
                          Model model, RedirectAttributes redirect) {
        if (resultado.hasErrors()) {
            return "admin/peliculas/form";
        }
        try {
            peliculaService.guardar(pelicula);
        } catch (ReglaNegocioException ex) {
            model.addAttribute("error", ex.getMessage());
            return "admin/peliculas/form";
        }
        redirect.addFlashAttribute("exito", "Película \"" + pelicula.getTitulo() + "\" guardada correctamente.");
        return "redirect:/admin/peliculas";
    }

    @PostMapping("/{id}/desactivar")
    public String desactivar(@PathVariable Long id, RedirectAttributes redirect) {
        peliculaService.desactivar(id);
        redirect.addFlashAttribute("exito", "La película fue desactivada. Ya no aparece en la cartelera.");
        return "redirect:/admin/peliculas";
    }
}
