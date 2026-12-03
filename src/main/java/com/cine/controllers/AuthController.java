package com.cine.controllers;

import com.cine.dto.RegistroForm;
import com.cine.service.ReglaNegocioException;
import com.cine.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    private final UsuarioService usuarioService;

    public AuthController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/registro")
    public String mostrarRegistro(Model model) {
        model.addAttribute("registroForm", new RegistroForm());
        return "registro";
    }

    @PostMapping("/registro")
    public String registrar(@Valid @ModelAttribute("registroForm") RegistroForm form,
                            BindingResult resultado, RedirectAttributes redirect) {
        if (form.getPassword() != null && !form.getPassword().equals(form.getConfirmarPassword())) {
            resultado.rejectValue("confirmarPassword", "noCoincide", "Las contraseñas no coinciden.");
        }
        if (resultado.hasErrors()) {
            return "registro";
        }
        try {
            usuarioService.registrar(form);
        } catch (ReglaNegocioException ex) {
            resultado.rejectValue("email", "duplicado", ex.getMessage());
            return "registro";
        }
        redirect.addFlashAttribute("exito", "Cuenta creada correctamente. Ya puede iniciar sesión.");
        return "redirect:/login";
    }
}
