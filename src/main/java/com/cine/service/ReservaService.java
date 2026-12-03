package com.cine.service;

import com.cine.domain.Reserva;
import java.util.List;

public interface ReservaService {

    Reserva reservar(Long funcionId, Integer cantidad, String emailUsuario);

    List<Reserva> misReservas(String emailUsuario);

    /** Busca una reserva verificando que pertenezca al usuario. */
    Reserva buscarPropia(Long id, String emailUsuario);

    void cancelar(Long id, String emailUsuario);

    List<Reserva> listarPorFuncion(Long funcionId);
}
