package com.cine.service;

import com.cine.domain.Rol;
import com.cine.domain.Usuario;
import com.cine.dto.RegistroForm;
import com.cine.dto.UsuarioForm;
import java.util.List;

public interface UsuarioService {

    List<Usuario> listar();

    Usuario buscarPorId(Long id);

    List<Rol> listarRoles();

    /** Registro público: siempre asigna el rol USUARIO. */
    Usuario registrar(RegistroForm form);

    /** Crear o editar desde la administración. */
    Usuario guardar(UsuarioForm form, String emailSesion);

    UsuarioForm convertirAFormulario(Long id);

    void desactivar(Long id, String emailSesion);

    long contar();
}
