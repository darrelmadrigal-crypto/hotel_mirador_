package com.estudiante.hotel_mirador_.controller;

import com.estudiante.hotel_mirador_.model.IncidenciaSistema;
import com.estudiante.hotel_mirador_.repository.IncidenciaSistemaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/soporte")
public class SoporteController {

    @Autowired
    private IncidenciaSistemaRepository incidenciaRepository;

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("incidencias", incidenciaRepository.findAll());
        model.addAttribute("incidencia", new IncidenciaSistema());
        return "soporte";
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute IncidenciaSistema incidencia) {
        incidenciaRepository.save(incidencia);
        return "redirect:/soporte?enviado=true";
    }

    @GetMapping("/resolver/{id}")
    public String marcarResuelto(@PathVariable Integer id) {
        incidenciaRepository.findById(id).ifPresent(inc -> {
            inc.setEstado("RESUELTO");
            incidenciaRepository.save(inc);
        });
        return "redirect:/soporte";
    }

    @GetMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Integer id) {
        incidenciaRepository.deleteById(id);
        return "redirect:/soporte";
    }
}