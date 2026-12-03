package com.cine.service;

import com.cine.domain.Pelicula;
import java.util.List;

public interface PeliculaService {

    List<Pelicula> listar();

    List<Pelicula> listarActivas();

    Pelicula buscarPorId(Long id);

    Pelicula guardar(Pelicula pelicula);

    void desactivar(Long id);

    List<String> listarGeneros();

    long contar();
}
