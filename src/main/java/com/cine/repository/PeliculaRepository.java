package com.cine.repository;

import com.cine.domain.Pelicula;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface PeliculaRepository extends JpaRepository<Pelicula, Long> {

    List<Pelicula> findAllByOrderByTituloAsc();

    List<Pelicula> findByActivaTrueOrderByTituloAsc();

    /** Géneros de las películas activas, para el filtro de la cartelera. */
    @Query("SELECT DISTINCT p.genero FROM Pelicula p WHERE p.activa = true ORDER BY p.genero")
    List<String> buscarGenerosActivos();
}
