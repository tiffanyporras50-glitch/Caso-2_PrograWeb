package com.cine.controllers;

import com.cine.domain.Funcion;
import com.cine.domain.Pelicula;
import com.cine.service.FuncionService;
import com.cine.service.PeliculaService;
import com.cine.service.ReglaNegocioException;
import com.cine.service.ReservaService;
import jakarta.validation.Valid;
import java.time.LocalDateTime;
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
@RequestMapping("/admin/funciones")
public class AdminFuncionController {

    private final FuncionService funcionService;
    private final PeliculaService peliculaService;
    private final ReservaService reservaService;

    public AdminFuncionController(FuncionService funcionService, PeliculaService peliculaService,
                                  ReservaService reservaService) {
        this.funcionService = funcionService;
        this.peliculaService = peliculaService;
        this.reservaService = reservaService;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("funciones", funcionService.listar());
        model.addAttribute("ahora", LocalDateTime.now());
        return "admin/funciones/lista";
    }

    @GetMapping("/{id}")
    public String ver(@PathVariable Long id, Model model) {
        Funcion funcion = funcionService.buscarPorId(id);
        model.addAttribute("funcion", funcion);
        model.addAttribute("confirmadas", funcionService.entradasConfirmadas(id));
        model.addAttribute("disponibles", funcionService.entradasDisponibles(funcion));
        model.addAttribute("reservas", reservaService.listarPorFuncion(id));
        return "admin/funciones/detalle";
    }

    @GetMapping("/nueva")
    public String nueva(Model model) {
        Funcion funcion = new Funcion();
        funcion.setPelicula(new Pelicula());
        model.addAttribute("funcion", funcion);
        model.addAttribute("peliculas", peliculaService.listar());
        return "admin/funciones/form";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("funcion", funcionService.buscarPorId(id));
        model.addAttribute("peliculas", peliculaService.listar());
        return "admin/funciones/form";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute("funcion") Funcion funcion, BindingResult resultado,
                          Model model, RedirectAttributes redirect) {
        if (resultado.hasErrors()) {
            model.addAttribute("peliculas", peliculaService.listar());
            return "admin/funciones/form";
        }
        try {
            funcionService.guardar(funcion);
        } catch (ReglaNegocioException ex) {
            model.addAttribute("error", ex.getMessage());
            model.addAttribute("peliculas", peliculaService.listar());
            return "admin/funciones/form";
        }
        redirect.addFlashAttribute("exito", "Función guardada correctamente.");
        return "redirect:/admin/funciones";
    }

    @PostMapping("/{id}/desactivar")
    public String desactivar(@PathVariable Long id, RedirectAttributes redirect) {
        funcionService.desactivar(id);
        redirect.addFlashAttribute("exito", "La función fue desactivada. Sus reservas se conservan en el historial.");
        return "redirect:/admin/funciones";
    }
}
