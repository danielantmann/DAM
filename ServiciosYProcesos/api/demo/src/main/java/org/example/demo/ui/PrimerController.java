package org.example.demo.ui;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/hola")
public class PrimerController {
    @RequestMapping
    public String mostrarPagina(Model model){
        model.addAttribute("titulo","Mensaje");
                return "primero";
    }
}
