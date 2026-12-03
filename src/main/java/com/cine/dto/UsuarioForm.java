package com.cine.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Datos del formulario de administración de usuarios (crear y editar). */
public class UsuarioForm {

    private Long id;

    @NotBlank(message = "El nombre es obligatorio.")
    @Size(max = 150, message = "El nombre admite como máximo 150 caracteres.")
    private String nombre;

    @NotBlank(message = "El correo es obligatorio.")
    @Email(message = "Ingrese un correo válido.")
    @Size(max = 200, message = "El correo admite como máximo 200 caracteres.")
    private String email;

    /** Obligatoria al crear; al editar, si se deja vacía se conserva la actual. */
    @Size(max = 72, message = "La contraseña admite como máximo 72 caracteres.")
    private String password;

    @NotNull(message = "Seleccione un rol.")
    private Long rolId;

    private Boolean activo = true;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Long getRolId() {
        return rolId;
    }

    public void setRolId(Long rolId) {
        this.rolId = rolId;
    }

    public Boolean getActivo() {
        return activo;
    }

    public void setActivo(Boolean activo) {
        this.activo = activo;
    }
}
