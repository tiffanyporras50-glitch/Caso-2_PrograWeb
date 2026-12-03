package com.cine.serviceimpl;

import com.cine.domain.Funcion;
import com.cine.domain.Pelicula;
import com.cine.repository.FuncionRepository;
import com.cine.repository.PeliculaRepository;
import com.cine.repository.ReservaRepository;
import com.cine.service.FuncionService;
import com.cine.service.ReglaNegocioException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class FuncionServiceImpl implements FuncionService {

    private final FuncionRepository funcionRepository;
    private final PeliculaRepository peliculaRepository;
    private final ReservaRepository reservaRepository;

    public FuncionServiceImpl(FuncionRepository funcionRepository, PeliculaRepository peliculaRepository,
                              ReservaRepository reservaRepository) {
        this.funcionRepository = funcionRepository;
        this.peliculaRepository = peliculaRepository;
        this.reservaRepository = reservaRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Funcion> listar() {
        return funcionRepository.findAllByOrderByFechaHoraDesc();
    }

    @Override
    @Transactional(readOnly = true)
    public Funcion buscarPorId(Long id) {
        return funcionRepository.findById(id)
                .orElseThrow(() -> new ReglaNegocioException("La función solicitada no existe."));
    }

    @Override
    @Transactional(readOnly = true)
    public Funcion buscarVisible(Long id) {
        Funcion funcion = buscarPorId(id);
        boolean visible = Boolean.TRUE.equals(funcion.getActiva())
                && Boolean.TRUE.equals(funcion.getPelicula().getActiva())
                && funcion.getFechaHora().isAfter(LocalDateTime.now());
        if (!visible) {
            throw new ReglaNegocioException("Esta función ya no está disponible en la cartelera.");
        }
        return funcion;
    }

    @Override
    @Transactional
    public Funcion guardar(Funcion funcion) {
        if (funcion.getPelicula() == null || funcion.getPelicula().getId() == null) {
            throw new ReglaNegocioException("Seleccione una película.");
        }
        Pelicula pelicula = peliculaRepository.findById(funcion.getPelicula().getId())
                .orElseThrow(() -> new ReglaNegocioException("La película seleccionada no existe."));
        funcion.setPelicula(pelicula);
        funcion.setSala(funcion.getSala().trim());
        if (funcion.getActiva() == null) {
            funcion.setActiva(true);
        }

        boolean esNueva = funcion.getId() == null;
        boolean salaOcupada = esNueva
                ? funcionRepository.existsBySalaAndFechaHora(funcion.getSala(), funcion.getFechaHora())
                : funcionRepository.existsBySalaAndFechaHoraAndIdNot(funcion.getSala(), funcion.getFechaHora(), funcion.getId());
        if (salaOcupada) {
            throw new ReglaNegocioException("Ya existe una función en esa sala para la misma fecha y hora.");
        }

        if (esNueva) {
            if (!funcion.getFechaHora().isAfter(LocalDateTime.now())) {
                throw new ReglaNegocioException("La fecha y hora de una nueva función debe ser futura.");
            }
            if (!Boolean.TRUE.equals(pelicula.getActiva())) {
                throw new ReglaNegocioException("No se pueden programar funciones de una película desactivada.");
            }
        } else {
            buscarPorId(funcion.getId()); // confirma que exista
            long confirmadas = entradasConfirmadas(funcion.getId());
            if (funcion.getCapacidad() < confirmadas) {
                throw new ReglaNegocioException("La capacidad no puede ser menor que las "
                        + confirmadas + " entradas ya confirmadas.");
            }
        }
        return funcionRepository.save(funcion);
    }

    @Override
    @Transactional
    public void desactivar(Long id) {
        // No se elimina: se conserva el historial de la función y sus reservas.
        Funcion funcion = buscarPorId(id);
        funcion.setActiva(false);
        funcionRepository.save(funcion);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Funcion> buscarCartelera(LocalDate desde, LocalDate hasta, String genero, String titulo) {
        LocalDateTime ahora = LocalDateTime.now();
        boolean hayFechas = desde != null || hasta != null;
        boolean hayGenero = StringUtils.hasText(genero);
        boolean hayTitulo = StringUtils.hasText(titulo);

        if (desde != null && hasta != null && desde.isAfter(hasta)) {
            throw new ReglaNegocioException("La fecha inicial no puede ser posterior a la fecha final.");
        }

        // Se usa la consulta del repositorio que corresponde al filtro principal.
        List<Funcion> funciones;
        if (hayFechas) {
            LocalDateTime inicio = desde != null ? desde.atStartOfDay() : ahora;
            LocalDateTime fin = hasta != null ? hasta.atTime(LocalTime.MAX) : ahora.plusYears(10);
            funciones = funcionRepository.buscarCarteleraPorFechas(ahora, inicio, fin);
        } else if (hayGenero) {
            funciones = funcionRepository.buscarCarteleraPorGenero(ahora, genero.trim());
        } else if (hayTitulo) {
            funciones = funcionRepository.buscarCarteleraPorTitulo(ahora, titulo.trim());
        } else {
            funciones = funcionRepository.buscarCartelera(ahora);
        }

        // Si se usaron varios filtros a la vez, se combinan sobre el resultado.
        if (hayGenero) {
            String generoBuscado = genero.trim();
            funciones = funciones.stream()
                    .filter(f -> f.getPelicula().getGenero().equalsIgnoreCase(generoBuscado))
                    .toList();
        }
        if (hayTitulo) {
            String tituloBuscado = titulo.trim().toLowerCase();
            funciones = funciones.stream()
                    .filter(f -> f.getPelicula().getTitulo().toLowerCase().contains(tituloBuscado))
                    .toList();
        }
        return funciones;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Funcion> proximas(int cantidad) {
        return funcionRepository.buscarCartelera(LocalDateTime.now()).stream()
                .limit(cantidad)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public long entradasConfirmadas(Long funcionId) {
        Long total = reservaRepository.sumarEntradasConfirmadas(funcionId);
        return total == null ? 0 : total;
    }

    @Override
    @Transactional(readOnly = true)
    public long entradasDisponibles(Funcion funcion) {
        long disponibles = funcion.getCapacidad() - entradasConfirmadas(funcion.getId());
        return Math.max(disponibles, 0);
    }

    @Override
    @Transactional(readOnly = true)
    public Map<Long, Long> calcularDisponibles(List<Funcion> funciones) {
        Map<Long, Long> disponibles = new HashMap<>();
        for (Funcion funcion : funciones) {
            disponibles.put(funcion.getId(), entradasDisponibles(funcion));
        }
        return disponibles;
    }

    @Override
    @Transactional(readOnly = true)
    public long contar() {
        return funcionRepository.count();
    }
}
