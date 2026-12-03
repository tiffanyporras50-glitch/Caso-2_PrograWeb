package com.cine.repository;

import com.cine.domain.Funcion;
import jakarta.persistence.LockModeType;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface FuncionRepository extends JpaRepository<Funcion, Long> {

    /*
     * Criterios de visibilidad de la cartelera (se aplican en todas las consultas):
     * función activa, película activa y fecha/hora posterior al momento actual.
     */

    /** Cartelera completa, sin filtros. */
    @Query("SELECT f FROM Funcion f JOIN FETCH f.pelicula p "
            + "WHERE f.activa = true AND p.activa = true AND f.fechaHora > :ahora "
            + "ORDER BY f.fechaHora")
    List<Funcion> buscarCartelera(@Param("ahora") LocalDateTime ahora);

    /** Consulta 1: cartelera filtrada por rango de fechas. */
    @Query("SELECT f FROM Funcion f JOIN FETCH f.pelicula p "
            + "WHERE f.activa = true AND p.activa = true AND f.fechaHora > :ahora "
            + "AND f.fechaHora BETWEEN :desde AND :hasta "
            + "ORDER BY f.fechaHora")
    List<Funcion> buscarCarteleraPorFechas(@Param("ahora") LocalDateTime ahora,
                                           @Param("desde") LocalDateTime desde,
                                           @Param("hasta") LocalDateTime hasta);

    /** Consulta 2: cartelera filtrada por género. */
    @Query("SELECT f FROM Funcion f JOIN FETCH f.pelicula p "
            + "WHERE f.activa = true AND p.activa = true AND f.fechaHora > :ahora "
            + "AND p.genero = :genero "
            + "ORDER BY f.fechaHora")
    List<Funcion> buscarCarteleraPorGenero(@Param("ahora") LocalDateTime ahora,
                                           @Param("genero") String genero);

    /** Consulta 3: cartelera filtrada por coincidencia parcial en el título. */
    @Query("SELECT f FROM Funcion f JOIN FETCH f.pelicula p "
            + "WHERE f.activa = true AND p.activa = true AND f.fechaHora > :ahora "
            + "AND LOWER(p.titulo) LIKE LOWER(CONCAT('%', :titulo, '%')) "
            + "ORDER BY f.fechaHora")
    List<Funcion> buscarCarteleraPorTitulo(@Param("ahora") LocalDateTime ahora,
                                           @Param("titulo") String titulo);

    /**
     * Bloquea la fila de la función (SELECT ... FOR UPDATE) mientras se crea una reserva.
     * Así dos reservas simultáneas de la misma función se atienden una después de la otra
     * y no se puede superar la capacidad.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT f FROM Funcion f WHERE f.id = :id")
    Optional<Funcion> buscarParaReservar(@Param("id") Long id);

    List<Funcion> findAllByOrderByFechaHoraDesc();

    boolean existsBySalaAndFechaHora(String sala, LocalDateTime fechaHora);

    boolean existsBySalaAndFechaHoraAndIdNot(String sala, LocalDateTime fechaHora, Long id);
}
