package com.kamaky.service;

import com.kamaky.domain.Usuario;
import com.kamaky.repository.UsuarioRepository;
import java.nio.charset.StandardCharsets;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RegistroService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public void registrar(String nombre, String correo, String contrasena) {

        nombre = nombre.trim();
        correo = correo.trim().toLowerCase(java.util.Locale.ROOT);

        if (nombre.isBlank() || nombre.length() > 80
                || correo.length() > 100
                || !correo.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new IllegalArgumentException("Datos de registro inválidos");
        }

        if (contrasena.length() < 8
                || contrasena.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException("Contraseña inválida");
        }

        if (usuarioRepository.existsByCorreo(correo)) {
            throw new IllegalArgumentException("El correo ya está registrado");
        }

        Usuario usuario = new Usuario();

        usuario.setNombre(nombre);
        usuario.setCorreo(correo);
        usuario.setContrasena(passwordEncoder.encode(contrasena));
        usuario.setRol("CLIENTE");

        usuarioRepository.save(usuario);
    }
}