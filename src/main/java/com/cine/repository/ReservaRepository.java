package com.cine.repository;

import com.cine.domain.Reserva;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    /** Suma de entradas CONFIRMADAS de una función (las canceladas no ocupan cupo). */
    @Query("SELECT COALESCE(SUM(r.cantidad), 0L) FROM Reserva r "
            + "WHERE r.funcion.id = :funcionId AND r.estado = 'CONFIRMADA'")
    Long sumarEntradasConfirmadas(@Param("funcionId") Long funcionId);

    List<Reserva> findByUsuarioEmailOrderByFechaCreacionDesc(String email);

    /** Busca la reserva solo si pertenece al usuario indicado (titularidad). */
    Optional<Reserva> findByIdAndUsuarioEmail(Long id, String email);

    List<Reserva> findByFuncionIdOrderByFechaCreacionDesc(Long funcionId);
}
