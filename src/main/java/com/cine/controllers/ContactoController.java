package com.cine.controllers;

import com.cine.dto.ContactoForm;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/contacto")
public class ContactoController {

    @GetMapping
    public String mostrarFormulario(Model model) {
        model.addAttribute("contactoForm", new ContactoForm());
        return "contacto";
    }

    @PostMapping
    public String enviar(@Valid @ModelAttribute("contactoForm") ContactoForm form,
                         BindingResult resultado, RedirectAttributes redirect) {
        if (resultado.hasErrors()) {
            return "contacto";
        }
        redirect.addFlashAttribute("exito", "¡Gracias, " + form.getNombre().trim()
                + "! Recibimos su mensaje sobre \"" + form.getAsunto().trim()
                + "\" y le responderemos a " + form.getEmail().trim() + ".");
        return "redirect:/contacto";
    }
}
