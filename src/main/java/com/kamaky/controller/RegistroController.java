package com.kamaky.controller;

import com.kamaky.service.RegistroService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/registro")
public class RegistroController {

    private final RegistroService registroService;

    @GetMapping("/nuevo")
    public String nuevo() {
        return "registro/nuevo";
    }

    @PostMapping("/guardar")
    public String guardar(@RequestParam String nombre,
            @RequestParam String correo,
            @RequestParam String contrasena,
            RedirectAttributes redirectAttributes) {

        try {
            registroService.registrar(nombre, correo, contrasena);

            redirectAttributes.addFlashAttribute("exito",
                    "Cuenta creada correctamente");

            return "redirect:/login";

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute("error",
                    e.getMessage());

            return "redirect:/registro/nuevo";
        }
    }
}