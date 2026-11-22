package com.estudiante.hotel_mirador_.controller;

import com.estudiante.hotel_mirador_.model.Usuario;
import com.estudiante.hotel_mirador_.repository.RolRepository;
import com.estudiante.hotel_mirador_.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/empleados")
public class EmpleadoController {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private RolRepository rolRepository;

    // LISTAR EMPLEADOS Y CARGAR FORMULARIO
    @GetMapping
    public String listar(Model model) {
        model.addAttribute("empleados", usuarioRepository.findAll());
        model.addAttribute("roles", rolRepository.findAll());
        model.addAttribute("empleado", new Usuario());
        return "empleados";
    }

    // GUARDAR NUEVO O ACTUALIZAR EXISTENTE
    @PostMapping("/guardar")
    public String guardar(@ModelAttribute Usuario empleado) {
        usuarioRepository.save(empleado);
        return "redirect:/empleados";
    }

    // CARGAR DATOS EN EL FORMULARIO PARA EDITAR
    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Integer id, Model model) {
        Usuario empleado = usuarioRepository.findById(id).orElse(new Usuario());
        model.addAttribute("empleado", empleado);
        model.addAttribute("empleados", usuarioRepository.findAll());
        model.addAttribute("roles", rolRepository.findAll());
        return "empleados";
    }

    // ELIMINAR EMPLEADO
    @GetMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Integer id) {
        usuarioRepository.deleteById(id);
        return "redirect:/empleados";
    }
}