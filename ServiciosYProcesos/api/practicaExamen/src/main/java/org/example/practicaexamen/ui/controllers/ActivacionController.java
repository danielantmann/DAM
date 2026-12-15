package org.example.practicaexamen.ui.controllers;

import org.example.practicaexamen.ui.service.AuthService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/auth")
public class ActivacionController {

    private final AuthService authService;

    public ActivacionController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/activar")
    public String activar(@RequestParam(required = false) String codigo, Model model) {
        boolean activado = authService.activar(codigo);

        if (!activado) {
            model.addAttribute("error", "Código de activación no válido");
            return "error";
        }

        model.addAttribute("codigo", "usuario activado");
        return "activacion";
    }
}