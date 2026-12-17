package com.kamaky.controller;

import com.kamaky.service.UsuarioService;
import java.security.Principal;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequiredArgsConstructor
@RequestMapping("/usuario")
public class UsuarioController {

    private final UsuarioService usuarioService;

    @GetMapping("/perfil")
    public String perfil(Model model, Principal principal) {

        var usuario = usuarioService
                .getUsuarioPorCorreo(principal.getName())
                .orElseThrow();

        model.addAttribute("nombre", usuario.getNombre());
        model.addAttribute("correo", usuario.getCorreo());
        model.addAttribute("rol", usuario.getRol());

        return "usuario/perfil";
    }
}