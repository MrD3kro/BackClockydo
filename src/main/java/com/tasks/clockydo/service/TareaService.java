package com.tasks.clockydo.service;

import com.tasks.clockydo.dto.TareaRequest;
import com.tasks.clockydo.dto.TareaResponse;
import com.tasks.clockydo.exception.RecursoNoEncontradoException;
import com.tasks.clockydo.model.Tarea;
import com.tasks.clockydo.model.Usuario;
import com.tasks.clockydo.repository.TareaRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;

@Service
public class TareaService {

    private static final String POR_HACER = "POR HACER";
    private static final String EN_PROGRESO = "EN PROGRESO";
    private static final String DONE = "DONE";

    private final TareaRepository tareaRepository;

    public TareaService(TareaRepository tareaRepository) {
        this.tareaRepository = tareaRepository;
    }

    public List<TareaResponse> listar(Usuario usuario) {
        return tareaRepository.findByUsuarioIdOrderByIdAsc(usuario.getId())
                .stream()
                .map(TareaResponse::desde)
                .toList();
    }

    public List<TareaResponse> listarPorEstado(Usuario usuario, String status) {
        return tareaRepository.findByUsuarioIdAndStatus(usuario.getId(), normalizarEstado(status))
                .stream()
                .map(TareaResponse::desde)
                .toList();
    }

    public TareaResponse buscarPorId(Long id, Usuario usuario) {
        return TareaResponse.desde(buscarTareaDelUsuario(id, usuario));
    }

    public TareaResponse crear(TareaRequest request, Usuario usuario) {
        Tarea tarea = new Tarea();
        aplicarDatos(tarea, request);
        tarea.setUsuario(usuario);

        return TareaResponse.desde(tareaRepository.save(tarea));
    }

    public TareaResponse actualizar(Long id, TareaRequest request, Usuario usuario) {
        Tarea tarea = buscarTareaDelUsuario(id, usuario);
        aplicarDatos(tarea, request);

        return TareaResponse.desde(tareaRepository.save(tarea));
    }

    public void eliminar(Long id, Usuario usuario) {
        Tarea tarea = buscarTareaDelUsuario(id, usuario);
        tareaRepository.delete(tarea);
    }

    private Tarea buscarTareaDelUsuario(Long id, Usuario usuario) {
        return tareaRepository.findByIdAndUsuarioId(id, usuario.getId())
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "Tarea no encontrada con el ID: " + id));
    }

    private void aplicarDatos(Tarea tarea, TareaRequest request) {
        tarea.setName(request.name().trim());
        tarea.setDescription(request.description() == null ? null : request.description().trim());
        tarea.setDueDate(request.dueDate());
        tarea.setStatus(normalizarEstado(request.status()));
        tarea.setFocusSessions(request.focusSessions() == null ? 0 : Math.max(0, request.focusSessions()));
        tarea.setFocusSeconds(request.focusSeconds() == null ? 0L : Math.max(0L, request.focusSeconds()));
    }

    // Acepta tanto los estados del frontend como los nombres de la guía.
    private String normalizarEstado(String status) {
        String valor = status == null ? "" : status.trim().toUpperCase(Locale.ROOT);

        if (valor.equals(DONE) || valor.equals("HECHA") || valor.equals("COMPLETADA")
                || valor.equals("COMPLETED")) {
            return DONE;
        }

        if (valor.contains("PROGRESO") || valor.contains("PROGRESS")) {
            return EN_PROGRESO;
        }

        return POR_HACER;
    }
}
