package com.estudiante.hotel_mirador_.controller;

import com.estudiante.hotel_mirador_.model.Usuario;
import com.estudiante.hotel_mirador_.repository.RolRepository;
import com.estudiante.hotel_mirador_.repository.UsuarioRepository;
import jakarta.servlet.http.HttpSession;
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

    private boolean esAdmin(HttpSession session) {
        Object rol = session.getAttribute("rolUsuario");
        return rol != null && ("ADMIN".equalsIgnoreCase(rol.toString()) || "ADMINISTRADOR".equalsIgnoreCase(rol.toString()));
    }

    // LISTAR EMPLEADOS Y CARGAR FORMULARIO
    @GetMapping
    public String listar(HttpSession session, Model model) {
        if (session.getAttribute("usuarioLogueado") == null) return "redirect:/login";
        if (!esAdmin(session)) return "redirect:/inicio?error=sin_permiso";

        model.addAttribute("empleados", usuarioRepository.findAll());
        model.addAttribute("roles", rolRepository.findAll());
        model.addAttribute("empleado", new Usuario());
        return "empleados";
    }

    // GUARDAR NUEVO O ACTUALIZAR EXISTENTE
    @PostMapping("/guardar")
    public String guardar(@ModelAttribute Usuario empleado, HttpSession session) {
        if (session.getAttribute("usuarioLogueado") == null) return "redirect:/login";
        if (!esAdmin(session)) return "redirect:/inicio?error=sin_permiso";

        usuarioRepository.save(empleado);
        return "redirect:/empleados";
    }

    // CARGAR DATOS EN EL FORMULARIO PARA EDITAR
    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Integer id, HttpSession session, Model model) {
        if (session.getAttribute("usuarioLogueado") == null) return "redirect:/login";
        if (!esAdmin(session)) return "redirect:/inicio?error=sin_permiso";

        Usuario empleado = usuarioRepository.findById(id).orElse(new Usuario());
        model.addAttribute("empleado", empleado);
        model.addAttribute("empleados", usuarioRepository.findAll());
        model.addAttribute("roles", rolRepository.findAll());
        return "empleados";
    }

    // ELIMINAR EMPLEADO
    @GetMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Integer id, HttpSession session) {
        if (session.getAttribute("usuarioLogueado") == null) return "redirect:/login";
        if (!esAdmin(session)) return "redirect:/inicio?error=sin_permiso";

        try {
            usuarioRepository.deleteById(id);
        } catch (Exception e) {
            return "redirect:/empleados?error=no_se_puede_eliminar";
        }
        return "redirect:/empleados";
    }
}