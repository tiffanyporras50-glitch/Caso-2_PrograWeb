package com.cine.controllers;

import com.cine.domain.Reserva;
import com.cine.service.ReglaNegocioException;
import com.cine.service.ReservaService;
import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Reservas del usuario autenticado. Principal.getName() devuelve su correo. */
@Controller
@RequestMapping("/reservas")
public class ReservaController {

    private final ReservaService reservaService;

    public ReservaController(ReservaService reservaService) {
        this.reservaService = reservaService;
    }

    @GetMapping
    public String misReservas(Principal principal, Model model) {
        model.addAttribute("reservas", reservaService.misReservas(principal.getName()));
        return "reservas/lista";
    }

    @PostMapping
    public String reservar(@RequestParam Long funcionId,
                           @RequestParam(required = false) Integer cantidad,
                           Principal principal, RedirectAttributes redirect) {
        try {
            Reserva reserva = reservaService.reservar(funcionId, cantidad, principal.getName());
            redirect.addFlashAttribute("exito", "Reserva #" + reserva.getId() + " confirmada por "
                    + reserva.getCantidad() + " entrada(s).");
            return "redirect:/reservas/" + reserva.getId();
        } catch (ReglaNegocioException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
            return "redirect:/cartelera/funciones/" + funcionId;
        }
    }

    @GetMapping("/{id}")
    public String verReserva(@PathVariable Long id, Principal principal, Model model,
                             RedirectAttributes redirect) {
        try {
            model.addAttribute("reserva", reservaService.buscarPropia(id, principal.getName()));
            return "reservas/detalle";
        } catch (ReglaNegocioException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
            return "redirect:/reservas";
        }
    }

    @PostMapping("/{id}/cancelar")
    public String cancelar(@PathVariable Long id, Principal principal, RedirectAttributes redirect) {
        try {
            reservaService.cancelar(id, principal.getName());
            redirect.addFlashAttribute("exito", "La reserva #" + id + " fue cancelada y el cupo quedó liberado.");
        } catch (ReglaNegocioException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/reservas";
    }
}
