package com.estudiante.hotel_mirador_.controller;

import com.estudiante.hotel_mirador_.model.Habitacion;
import com.estudiante.hotel_mirador_.repository.HabitacionRepository;
import com.estudiante.hotel_mirador_.repository.TipoHabitacionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/habitaciones")
public class HabitacionController {

    @Autowired
    private HabitacionRepository habitacionRepository;

    @Autowired
    private TipoHabitacionRepository tipoHabitacionRepository;

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("habitaciones", habitacionRepository.findAll());
        model.addAttribute("tipos", tipoHabitacionRepository.findAll());
        model.addAttribute("habitacion", new Habitacion());
        return "habitaciones";
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute Habitacion habitacion) {
        habitacionRepository.save(habitacion);
        return "redirect:/habitaciones";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Integer id, Model model) {
        Habitacion habitacion = habitacionRepository.findById(id).orElse(new Habitacion());
        model.addAttribute("habitacion", habitacion);
        model.addAttribute("habitaciones", habitacionRepository.findAll());
        model.addAttribute("tipos", tipoHabitacionRepository.findAll());
        return "habitaciones";
    }

    @GetMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Integer id) {
        try {
            habitacionRepository.deleteById(id);
        } catch (Exception e) {
            return "redirect:/habitaciones?error=tiene_reservas";
        }
        return "redirect:/habitaciones";
    }
}