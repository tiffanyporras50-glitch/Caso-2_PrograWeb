package com.cine.service;

import com.cine.domain.Funcion;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface FuncionService {

    List<Funcion> listar();

    Funcion buscarPorId(Long id);

    /** Devuelve la función solo si cumple los criterios de la cartelera pública. */
    Funcion buscarVisible(Long id);

    Funcion guardar(Funcion funcion);

    void desactivar(Long id);

    List<Funcion> buscarCartelera(LocalDate desde, LocalDate hasta, String genero, String titulo);

    List<Funcion> proximas(int cantidad);

    long entradasConfirmadas(Long funcionId);

    long entradasDisponibles(Funcion funcion);

    /** Mapa idFuncion -> entradas disponibles, para mostrar en la cartelera. */
    Map<Long, Long> calcularDisponibles(List<Funcion> funciones);

    long contar();
}
