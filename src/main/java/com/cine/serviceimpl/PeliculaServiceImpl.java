package com.cine.serviceimpl;

import com.cine.domain.Pelicula;
import com.cine.repository.PeliculaRepository;
import com.cine.service.PeliculaService;
import com.cine.service.ReglaNegocioException;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PeliculaServiceImpl implements PeliculaService {

    private final PeliculaRepository peliculaRepository;

    public PeliculaServiceImpl(PeliculaRepository peliculaRepository) {
        this.peliculaRepository = peliculaRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Pelicula> listar() {
        return peliculaRepository.findAllByOrderByTituloAsc();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Pelicula> listarActivas() {
        return peliculaRepository.findByActivaTrueOrderByTituloAsc();
    }

    @Override
    @Transactional(readOnly = true)
    public Pelicula buscarPorId(Long id) {
        return peliculaRepository.findById(id)
                .orElseThrow(() -> new ReglaNegocioException("La película solicitada no existe."));
    }

    @Override
    @Transactional
    public Pelicula guardar(Pelicula pelicula) {
        if (pelicula.getId() != null) {
            buscarPorId(pelicula.getId()); // confirma que exista antes de editar
        }
        pelicula.setTitulo(pelicula.getTitulo().trim());
        pelicula.setGenero(pelicula.getGenero().trim());
        pelicula.setSinopsis(pelicula.getSinopsis().trim());
        if (pelicula.getActiva() == null) {
            pelicula.setActiva(true);
        }
        return peliculaRepository.save(pelicula);
    }

    @Override
    @Transactional
    public void desactivar(Long id) {
        // No se elimina: así se conserva el historial de funciones y reservas.
        Pelicula pelicula = buscarPorId(id);
        pelicula.setActiva(false);
        peliculaRepository.save(pelicula);
    }

    @Override
    @Transactional(readOnly = true)
    public List<String> listarGeneros() {
        return peliculaRepository.buscarGenerosActivos();
    }

    @Override
    @Transactional(readOnly = true)
    public long contar() {
        return peliculaRepository.count();
    }
}
