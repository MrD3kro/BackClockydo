package com.tasks.clockydo.repository;

import com.tasks.clockydo.model.Tarea;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TareaRepository extends JpaRepository<Tarea, Long> {

    List<Tarea> findByUsuarioIdOrderByIdAsc(Long idUsuario);

    List<Tarea> findByUsuarioIdAndStatus(Long idUsuario, String status);

    Optional<Tarea> findByIdAndUsuarioId(Long id, Long idUsuario);

    void deleteByIdAndUsuarioId(Long id, Long idUsuario);

    boolean existsByIdAndUsuarioId(Long id, Long idUsuario);
}
