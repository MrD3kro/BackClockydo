package com.tasks.clockydo.controller;

import com.tasks.clockydo.dto.TareaRequest;
import com.tasks.clockydo.dto.TareaResponse;
import com.tasks.clockydo.model.Usuario;
import com.tasks.clockydo.service.SesionService;
import com.tasks.clockydo.service.TareaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/tasks")
@Tag(name = "Tareas", description = "CRUD de tareas del usuario autenticado")
public class TareaController {

    private final TareaService tareaService;
    private final SesionService sesionService;

    public TareaController(TareaService tareaService, SesionService sesionService) {
        this.tareaService = tareaService;
        this.sesionService = sesionService;
    }

    @GetMapping
    @Operation(summary = "Recupera todas las tareas del usuario autenticado")
    public ResponseEntity<List<TareaResponse>> listar(
            @AuthenticationPrincipal Jwt token,
            @RequestParam(required = false) String status) {

        Usuario usuario = sesionService.usuario(token);

        if (status != null && !status.isBlank()) {
            return ResponseEntity.ok(tareaService.listarPorEstado(usuario, status));
        }

        return ResponseEntity.ok(tareaService.listar(usuario));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Recupera una tarea por su ID")
    public ResponseEntity<TareaResponse> buscar(@PathVariable Long id,
                                                @AuthenticationPrincipal Jwt token) {
        return ResponseEntity.ok(tareaService.buscarPorId(id, sesionService.usuario(token)));
    }

    @PostMapping
    @Operation(summary = "Crea una nueva tarea")
    public ResponseEntity<TareaResponse> crear(@Valid @RequestBody TareaRequest request,
                                               @AuthenticationPrincipal Jwt token) {
        TareaResponse creada = tareaService.crear(request, sesionService.usuario(token));
        return ResponseEntity.status(HttpStatus.CREATED).body(creada);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualiza los datos o el estado de una tarea")
    public ResponseEntity<TareaResponse> actualizar(@PathVariable Long id,
                                                    @Valid @RequestBody TareaRequest request,
                                                    @AuthenticationPrincipal Jwt token) {
        return ResponseEntity.ok(tareaService.actualizar(id, request, sesionService.usuario(token)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Elimina una tarea por su ID")
    public ResponseEntity<Void> eliminar(@PathVariable Long id,
                                         @AuthenticationPrincipal Jwt token) {
        tareaService.eliminar(id, sesionService.usuario(token));
        return ResponseEntity.noContent().build();
    }
}
