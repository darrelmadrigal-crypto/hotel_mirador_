package com.estudiante.hotel_mirador_.controller;

import com.estudiante.hotel_mirador_.model.Habitacion;
import com.estudiante.hotel_mirador_.repository.HabitacionRepository;
import com.estudiante.hotel_mirador_.repository.TipoHabitacionRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/habitaciones")
public class HabitacionController {

    private final HabitacionRepository habitacionRepository;
    private final TipoHabitacionRepository tipoHabitacionRepository;

    public HabitacionController(HabitacionRepository habitacionRepository,
                                TipoHabitacionRepository tipoHabitacionRepository) {
        this.habitacionRepository = habitacionRepository;
        this.tipoHabitacionRepository = tipoHabitacionRepository;
    }

    @GetMapping
    public String listar(HttpSession session, Model model) {
        if (session.getAttribute("usuarioLogueado") == null) {
            return "redirect:/login";
        }

        model.addAttribute("habitacion", new Habitacion());
        return mostrarFormulario(model);
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute("habitacion") Habitacion habitacion,
                          BindingResult errores,
                          HttpSession session,
                          Model model) {
        if (session.getAttribute("usuarioLogueado") == null) {
            return "redirect:/login";
        }
        if (!esAdmin(session)) {
            return "redirect:/habitaciones?error=sin_permiso";
        }
        if (errores.hasErrors()) {
            return mostrarError(model, "Revise los datos ingresados.");
        }

        String codigo = habitacion.getCodigo();
        if (codigo == null || codigo.isBlank() || codigo.trim().length() > 15) {
            return mostrarError(model, "Ingrese un código de 1 a 15 caracteres.");
        }
        habitacion.setCodigo(codigo.trim());

        Integer id = habitacion.getIdHabitacion();
        if (id != null && !habitacionRepository.existsById(id)) {
            return "redirect:/habitaciones?error=inexistente";
        }

        var tipo = habitacion.getTipoHabitacion();
        if (tipo == null || tipo.getIdTipo() == null) {
            return mostrarError(model, "Seleccione un tipo de habitación.");
        }

        var tipoRegistrado = tipoHabitacionRepository.findById(tipo.getIdTipo());
        if (tipoRegistrado.isEmpty()) {
            return mostrarError(model, "Seleccione un tipo de habitación válido.");
        }
        habitacion.setTipoHabitacion(tipoRegistrado.get());

        String estado = habitacion.getEstado();
        if (!"ACTIVA".equals(estado) && !"MANTENIMIENTO".equals(estado)) {
            return mostrarError(model, "Seleccione un estado válido.");
        }

        if (codigoDuplicado(habitacion)) {
            return mostrarError(model,
                    "Ya existe una habitación con el código " + habitacion.getCodigo() + ".");
        }

        try {
            habitacionRepository.saveAndFlush(habitacion);
        } catch (DataIntegrityViolationException e) {
            if (codigoDuplicado(habitacion)) {
                return mostrarError(model,
                        "Ya existe una habitación con el código " + habitacion.getCodigo() + ".");
            }
            return mostrarError(model, "No se pudo guardar la habitación. Revise los datos ingresados.");
        }

        return "redirect:/habitaciones";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Integer id, HttpSession session, Model model) {
        if (session.getAttribute("usuarioLogueado") == null) {
            return "redirect:/login";
        }
        if (!esAdmin(session)) {
            return "redirect:/habitaciones?error=sin_permiso";
        }

        var habitacion = habitacionRepository.findById(id);
        if (habitacion.isEmpty()) {
            return "redirect:/habitaciones?error=inexistente";
        }

        model.addAttribute("habitacion", habitacion.get());
        return mostrarFormulario(model);
    }

    @GetMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Integer id, HttpSession session) {
        if (session.getAttribute("usuarioLogueado") == null) {
            return "redirect:/login";
        }
        if (!esAdmin(session)) {
            return "redirect:/habitaciones?error=sin_permiso";
        }

        try {
            habitacionRepository.deleteById(id);
        } catch (DataIntegrityViolationException e) {
            return "redirect:/habitaciones?error=tiene_reservas";
        }

        return "redirect:/habitaciones";
    }

    private boolean codigoDuplicado(Habitacion habitacion) {
        return habitacionRepository.findAll().stream()
                .anyMatch(otra -> !otra.getIdHabitacion().equals(habitacion.getIdHabitacion())
                        && habitacion.getCodigo().equalsIgnoreCase(otra.getCodigo()));
    }

    private String mostrarError(Model model, String mensaje) {
        model.addAttribute("errorHabitacion", mensaje);
        return mostrarFormulario(model);
    }

    private String mostrarFormulario(Model model) {
        model.addAttribute("habitaciones", habitacionRepository.findAll());
        model.addAttribute("tipos", tipoHabitacionRepository.findAll());
        return "habitaciones";
    }

    private boolean esAdmin(HttpSession session) {
        Object rol = session.getAttribute("rolUsuario");
        return rol != null && ("ADMIN".equalsIgnoreCase(rol.toString())
                || "ADMINISTRADOR".equalsIgnoreCase(rol.toString()));
    }
}