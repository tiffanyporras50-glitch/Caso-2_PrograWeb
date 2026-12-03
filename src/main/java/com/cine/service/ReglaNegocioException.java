package com.cine.service;

/** Error de validación de negocio con un mensaje claro para mostrar al usuario. */
public class ReglaNegocioException extends RuntimeException {

    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
