package com.estudiante.hotel_mirador_.controller;

import com.estudiante.hotel_mirador_.model.Huesped;
import com.estudiante.hotel_mirador_.repository.HuespedRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/huespedes")
public class HuespedController {

    @Autowired
    private HuespedRepository huespedRepository;

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("huespedes", huespedRepository.findAll());
        model.addAttribute("huesped", new Huesped());
        return "huespedes";
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute Huesped huesped) {
        huespedRepository.save(huesped);
        return "redirect:/huespedes";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Integer id, Model model) {
        Huesped huesped = huespedRepository.findById(id).orElse(new Huesped());
        model.addAttribute("huesped", huesped);
        model.addAttribute("huespedes", huespedRepository.findAll());
        return "huespedes";
    }

    @GetMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Integer id) {
        try {
            huespedRepository.deleteById(id);
        } catch (Exception e) {
            return "redirect:/huespedes?error=tiene_reservas";
        }
        return "redirect:/huespedes";
    }
}