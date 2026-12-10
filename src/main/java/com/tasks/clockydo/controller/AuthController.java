package com.tasks.clockydo.controller;

import com.tasks.clockydo.dto.LoginRequest;
import com.tasks.clockydo.dto.RegistroRequest;
import com.tasks.clockydo.dto.TokenResponse;
import com.tasks.clockydo.dto.UsuarioResponse;
import com.tasks.clockydo.model.Usuario;
import com.tasks.clockydo.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Cuentas", description = "Crear una cuenta e iniciar sesión")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/registro")
    @Operation(summary = "Crea una cuenta de usuario y devuelve un token")
    public ResponseEntity<TokenResponse> registrar(@Valid @RequestBody RegistroRequest request) {
        Usuario creado = authService.registrar(request);
        String token = authService.login(new LoginRequest(request.correo(), request.contrasena()));

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new TokenResponse(token, UsuarioResponse.desde(creado)));
    }

    @PostMapping("/login")
    @Operation(summary = "Inicia sesión y devuelve un token")
    public ResponseEntity<TokenResponse> login(@Valid @RequestBody LoginRequest request) {
        String token = authService.login(request);
        Usuario usuario = authService.buscarPorCorreo(request.correo());

        return ResponseEntity.ok(new TokenResponse(token, UsuarioResponse.desde(usuario)));
    }
}
