package com.estudiante.hotel_mirador_.controller;

import com.estudiante.hotel_mirador_.model.IncidenciaSistema;
import com.estudiante.hotel_mirador_.repository.IncidenciaSistemaRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/soporte")
public class SoporteController {

    @Autowired
    private IncidenciaSistemaRepository incidenciaRepository;

    private boolean esAdmin(HttpSession session) {
        Object rol = session.getAttribute("rolUsuario");
        return rol != null && ("ADMIN".equalsIgnoreCase(rol.toString()) || "ADMINISTRADOR".equalsIgnoreCase(rol.toString()));
    }

    @GetMapping
    public String listar(HttpSession session, Model model) {
        if (session.getAttribute("usuarioLogueado") == null) return "redirect:/login";

        model.addAttribute("incidencias", incidenciaRepository.findAll());
        model.addAttribute("incidencia", new IncidenciaSistema());
        return "soporte";
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute IncidenciaSistema incidencia, HttpSession session) {
        if (session.getAttribute("usuarioLogueado") == null) return "redirect:/login";

        incidenciaRepository.save(incidencia);
        return "redirect:/soporte?enviado=true";
    }

    @GetMapping("/resolver/{id}")
    public String marcarResuelto(@PathVariable Integer id, HttpSession session) {
        if (session.getAttribute("usuarioLogueado") == null) return "redirect:/login";
        if (!esAdmin(session)) return "redirect:/soporte?error=sin_permiso";

        incidenciaRepository.findById(id).ifPresent(inc -> {
            inc.setEstado("RESUELTO");
            incidenciaRepository.save(inc);
        });
        return "redirect:/soporte";
    }

    @GetMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Integer id, HttpSession session) {
        if (session.getAttribute("usuarioLogueado") == null) return "redirect:/login";
        if (!esAdmin(session)) return "redirect:/soporte?error=sin_permiso";

        incidenciaRepository.deleteById(id);
        return "redirect:/soporte";
    }
}