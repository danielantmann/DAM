package org.example.practicaexamen.ui.controllers;

import org.example.practicaexamen.ui.service.MailService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/mail")
public class MailSendController {

    private final MailService mailService;

    public MailSendController(MailService mailService) {
        this.mailService = mailService;
    }

    @GetMapping
    public String mensajeActivacion(
            @RequestParam(defaultValue = "test@practica.local") String email,
            @RequestParam(defaultValue = "Usuario") String nombreUsuario,
            @RequestParam(defaultValue = "codigo-prueba") String codigoActivacion
    ) {
        mailService.enviarActivacion(email, nombreUsuario, codigoActivacion);
        return "ok";
    }
}