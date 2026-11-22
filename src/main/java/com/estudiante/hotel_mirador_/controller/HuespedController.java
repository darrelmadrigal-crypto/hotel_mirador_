package com.estudiante.hotel_mirador_.controller;

import com.estudiante.hotel_mirador_.model.Huesped;
import com.estudiante.hotel_mirador_.repository.HuespedRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/huespedes")
public class HuespedController {

    @Autowired
    private HuespedRepository huespedRepository;

    private boolean esAdmin(HttpSession session) {
        Object rol = session.getAttribute("rolUsuario");
        return rol != null && ("ADMIN".equalsIgnoreCase(rol.toString()) || "ADMINISTRADOR".equalsIgnoreCase(rol.toString()));
    }

    @GetMapping
    public String listar(HttpSession session, Model model) {
        if (session.getAttribute("usuarioLogueado") == null) return "redirect:/login";

        model.addAttribute("huespedes", huespedRepository.findAll());
        model.addAttribute("huesped", new Huesped());
        return "huespedes";
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute Huesped huesped, HttpSession session) {
        if (session.getAttribute("usuarioLogueado") == null) return "redirect:/login";

        huespedRepository.save(huesped);
        return "redirect:/huespedes";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Integer id, HttpSession session, Model model) {
        if (session.getAttribute("usuarioLogueado") == null) return "redirect:/login";

        Huesped huesped = huespedRepository.findById(id).orElse(new Huesped());
        model.addAttribute("huesped", huesped);
        model.addAttribute("huespedes", huespedRepository.findAll());
        return "huespedes";
    }

    @GetMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Integer id, HttpSession session) {
        if (session.getAttribute("usuarioLogueado") == null) return "redirect:/login";
        if (!esAdmin(session)) return "redirect:/huespedes?error=sin_permiso";

        try {
            huespedRepository.deleteById(id);
        } catch (Exception e) {
            return "redirect:/huespedes?error=tiene_reservas";
        }
        return "redirect:/huespedes";
    }
}