package com.cine.controllers;

import com.cine.dto.UsuarioForm;
import com.cine.service.ReglaNegocioException;
import com.cine.service.UsuarioService;
import jakarta.validation.Valid;
import java.security.Principal;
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
@RequestMapping("/admin/usuarios")
public class AdminUsuarioController {

    private final UsuarioService usuarioService;

    public AdminUsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("usuarios", usuarioService.listar());
        return "admin/usuarios/lista";
    }

    @GetMapping("/{id}")
    public String ver(@PathVariable Long id, Model model) {
        model.addAttribute("usuario", usuarioService.buscarPorId(id));
        return "admin/usuarios/detalle";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("usuarioForm", new UsuarioForm());
        model.addAttribute("roles", usuarioService.listarRoles());
        return "admin/usuarios/form";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("usuarioForm", usuarioService.convertirAFormulario(id));
        model.addAttribute("roles", usuarioService.listarRoles());
        return "admin/usuarios/form";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute("usuarioForm") UsuarioForm form, BindingResult resultado,
                          Principal principal, Model model, RedirectAttributes redirect) {
        if (resultado.hasErrors()) {
            model.addAttribute("roles", usuarioService.listarRoles());
            return "admin/usuarios/form";
        }
        try {
            usuarioService.guardar(form, principal.getName());
        } catch (ReglaNegocioException ex) {
            model.addAttribute("error", ex.getMessage());
            model.addAttribute("roles", usuarioService.listarRoles());
            return "admin/usuarios/form";
        }
        redirect.addFlashAttribute("exito", "Usuario " + form.getEmail().trim() + " guardado correctamente.");
        return "redirect:/admin/usuarios";
    }

    @PostMapping("/{id}/desactivar")
    public String desactivar(@PathVariable Long id, Principal principal, RedirectAttributes redirect) {
        try {
            usuarioService.desactivar(id, principal.getName());
            redirect.addFlashAttribute("exito", "El usuario fue desactivado y ya no puede iniciar sesión.");
        } catch (ReglaNegocioException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/usuarios";
    }
}
