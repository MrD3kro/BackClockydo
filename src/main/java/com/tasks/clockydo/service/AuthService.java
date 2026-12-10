package com.tasks.clockydo.service;

import com.tasks.clockydo.dto.LoginRequest;
import com.tasks.clockydo.dto.RegistroRequest;
import com.tasks.clockydo.exception.BadRequestException;
import com.tasks.clockydo.exception.CredencialesInvalidasException;
import com.tasks.clockydo.exception.RecursoNoEncontradoException;
import com.tasks.clockydo.model.RolUsuario;
import com.tasks.clockydo.model.Usuario;
import com.tasks.clockydo.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;

    public AuthService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder, TokenService tokenService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
    }

    public Usuario registrar(RegistroRequest request) {
        String correo = request.correo().trim().toLowerCase();

        if (usuarioRepository.existsByCorreo(correo)) {
            throw new BadRequestException("Ya existe una cuenta con el correo " + correo);
        }

        Usuario usuario = new Usuario();
        usuario.setNombreCompleto(request.nombreCompleto().trim());
        usuario.setCorreo(correo);
        usuario.setContrasena(passwordEncoder.encode(request.contrasena()));
        usuario.setRol(RolUsuario.usuario);
        return usuarioRepository.save(usuario);
    }

    public String login(LoginRequest request) {
        String correo = request.correo().trim().toLowerCase();
        Usuario usuario = usuarioRepository.findByCorreo(correo)
                .orElseThrow(CredencialesInvalidasException::new);

        if (!passwordEncoder.matches(request.contrasena(), usuario.getContrasena())) {
            throw new CredencialesInvalidasException();
        }

        return tokenService.generar(usuario);
    }

    public Usuario buscarPorCorreo(String correo) {
        return usuarioRepository.findByCorreo(correo.trim().toLowerCase())
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe una cuenta con el correo " + correo));
    }
}
