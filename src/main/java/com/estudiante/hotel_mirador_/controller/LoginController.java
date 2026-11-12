package com.estudiante.hotel_mirador_.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LoginController {

    @GetMapping("/")
    public String mostrarLogin() {
        return "login";
    }

    @GetMapping("/inicio")
    public String mostrarInicio() {
        return "inicio";
    }

    @GetMapping("/reserva")
    public String mostrarReservas() {
        return "reserva";
    }

    @GetMapping("/reservas")
    public String mostrarListadoReservas() {
        return "reservas";
    }


    @GetMapping("/reserva/editar")
    public String mostrarEditarReserva() {
        return "editar-reserva";
    }

    @GetMapping("/reportes")
    public String mostrarReportes() {
        return "reportes";}
}