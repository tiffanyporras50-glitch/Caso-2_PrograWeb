package com.cine.serviceimpl;

import com.cine.domain.Funcion;
import com.cine.domain.Reserva;
import com.cine.domain.Usuario;
import com.cine.repository.FuncionRepository;
import com.cine.repository.ReservaRepository;
import com.cine.repository.UsuarioRepository;
import com.cine.service.ReglaNegocioException;
import com.cine.service.ReservaService;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReservaServiceImpl implements ReservaService {

    private final ReservaRepository reservaRepository;
    private final FuncionRepository funcionRepository;
    private final UsuarioRepository usuarioRepository;

    public ReservaServiceImpl(ReservaRepository reservaRepository, FuncionRepository funcionRepository,
                              UsuarioRepository usuarioRepository) {
        this.reservaRepository = reservaRepository;
        this.funcionRepository = funcionRepository;
        this.usuarioRepository = usuarioRepository;
    }

    /*
     * Control de cupo con solicitudes simultáneas:
     * 1. Lo primero que se hace es bloquear la fila de la función (SELECT ... FOR UPDATE).
     *    Si otra persona está reservando la misma función, esta transacción espera.
     * 2. Con READ_COMMITTED, la suma de entradas ve las reservas que la otra transacción ya guardó.
     * Así nunca se vende más que la capacidad.
     */
    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public Reserva reservar(Long funcionId, Integer cantidad, String emailUsuario) {
        if (cantidad == null || cantidad <= 0) {
            throw new ReglaNegocioException("La cantidad de entradas debe ser mayor que cero.");
        }

        Funcion funcion = funcionRepository.buscarParaReservar(funcionId)
                .orElseThrow(() -> new ReglaNegocioException("La función seleccionada no existe."));

        boolean disponible = Boolean.TRUE.equals(funcion.getActiva())
                && Boolean.TRUE.equals(funcion.getPelicula().getActiva())
                && funcion.getFechaHora().isAfter(LocalDateTime.now());
        if (!disponible) {
            throw new ReglaNegocioException("La función ya no está disponible para reservar.");
        }

        Long ocupadas = reservaRepository.sumarEntradasConfirmadas(funcionId);
        long disponibles = funcion.getCapacidad() - (ocupadas == null ? 0 : ocupadas);
        if (cantidad > disponibles) {
            throw new ReglaNegocioException(disponibles <= 0
                    ? "La función está agotada."
                    : "Solo quedan " + disponibles + " entradas disponibles para esta función.");
        }

        Usuario usuario = usuarioRepository.findByEmail(emailUsuario)
                .orElseThrow(() -> new ReglaNegocioException("No se encontró el usuario de la sesión."));

        Reserva reserva = new Reserva();
        reserva.setUsuario(usuario);
        reserva.setFuncion(funcion);
        reserva.setCantidad(cantidad);
        reserva.setEstado(Reserva.CONFIRMADA);
        return reservaRepository.save(reserva);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Reserva> misReservas(String emailUsuario) {
        return reservaRepository.findByUsuarioEmailOrderByFechaCreacionDesc(emailUsuario);
    }

    @Override
    @Transactional(readOnly = true)
    public Reserva buscarPropia(Long id, String emailUsuario) {
        return reservaRepository.findByIdAndUsuarioEmail(id, emailUsuario)
                .orElseThrow(() -> new ReglaNegocioException("La reserva no existe o no le pertenece."));
    }

    @Override
    @Transactional
    public void cancelar(Long id, String emailUsuario) {
        Reserva reserva = buscarPropia(id, emailUsuario);
        if (Reserva.CANCELADA.equals(reserva.getEstado())) {
            throw new ReglaNegocioException("La reserva ya estaba cancelada.");
        }
        if (!reserva.getFuncion().getFechaHora().isAfter(LocalDateTime.now())) {
            throw new ReglaNegocioException("No se puede cancelar: la función ya empezó.");
        }
        // No se borra: queda en el historial como CANCELADA y deja de ocupar cupo.
        reserva.setEstado(Reserva.CANCELADA);
        reservaRepository.save(reserva);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Reserva> listarPorFuncion(Long funcionId) {
        return reservaRepository.findByFuncionIdOrderByFechaCreacionDesc(funcionId);
    }
}
