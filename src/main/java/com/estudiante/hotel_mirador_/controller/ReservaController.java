package com.estudiante.hotel_mirador_.controller;

import com.estudiante.hotel_mirador_.model.Huesped;
import com.estudiante.hotel_mirador_.model.Reserva;
import com.estudiante.hotel_mirador_.repository.EstadoReservaRepository;
import com.estudiante.hotel_mirador_.repository.HabitacionRepository;
import com.estudiante.hotel_mirador_.repository.HuespedRepository;
import com.estudiante.hotel_mirador_.repository.ReservaRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@Controller
@RequestMapping("/reservas")
public class ReservaController {

    private final ReservaRepository reservaRepository;
    private final HuespedRepository huespedRepository;
    private final HabitacionRepository habitacionRepository;
    private final EstadoReservaRepository estadoReservaRepository;

    public ReservaController(ReservaRepository reservaRepository,
                             HuespedRepository huespedRepository,
                             HabitacionRepository habitacionRepository,
                             EstadoReservaRepository estadoReservaRepository) {
        this.reservaRepository = reservaRepository;
        this.huespedRepository = huespedRepository;
        this.habitacionRepository = habitacionRepository;
        this.estadoReservaRepository = estadoReservaRepository;
    }

    @GetMapping
    public String listarReservas(
            @RequestParam(name = "entrada", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate entrada,
            @RequestParam(name = "salida", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate salida,
            HttpSession session,
            Model model) {

        if (session.getAttribute("usuarioLogueado") == null) {
            return "redirect:/login";
        }

        if (entrada != null || salida != null) {
            model.addAttribute("entrada", entrada);
            model.addAttribute("salida", salida);

            if (entrada == null || salida == null || !salida.isAfter(entrada)) {
                model.addAttribute("errorDisponibilidad",
                        "Seleccione ambas fechas. La salida debe ser posterior a la entrada.");
            } else {
                model.addAttribute("habitacionesDisponibles",
                        habitacionRepository.buscarDisponibles(entrada, salida));
            }
        }

        model.addAttribute("reservas", reservaRepository.findAll());
        model.addAttribute("habitaciones", habitacionRepository.findAll());
        model.addAttribute("estados", estadoReservaRepository.findAll());
        model.addAttribute("reserva", new Reserva());
        return "reservas";
    }

    @Transactional
    @PostMapping("/guardar")
    public String guardarReserva(
            @ModelAttribute("reserva") Reserva reserva,
            BindingResult errores,
            @RequestParam(required = false) String identificacionHuesped,
            @RequestParam(required = false) String nombreHuesped,
            @RequestParam(required = false) String telefonoHuesped,
            @RequestParam(required = false) String correoHuesped,
            HttpSession session,
            Model model) {

        if (session.getAttribute("usuarioLogueado") == null) {
            return "redirect:/login";
        }

        LocalDate entrada = reserva.getFechaEntrada();
        LocalDate salida = reserva.getFechaSalida();
        boolean nueva = reserva.getIdReserva() == null;

        if (entrada == null || salida == null) {
            errores.reject("fechas",
                    "Ingrese una fecha de entrada y una fecha de salida válidas.");
        } else if (!salida.isAfter(entrada)) {
            errores.reject("ordenFechas",
                    "La fecha de salida debe ser posterior a la fecha de entrada.");
        }

        if (nueva && (identificacionHuesped == null || identificacionHuesped.isBlank()
                || nombreHuesped == null || nombreHuesped.isBlank())) {
            errores.reject("huesped",
                    "Complete la identificación y el nombre del huésped.");
        }

        if (reserva.getHabitacion() == null
                || reserva.getHabitacion().getIdHabitacion() == null
                || reserva.getEstadoReserva() == null
                || reserva.getEstadoReserva().getIdEstado() == null) {
            errores.reject("seleccion", "Seleccione una habitación y un estado.");
        }

        if (errores.hasErrors()) {
            String mensaje = errores.hasGlobalErrors()
                    ? errores.getGlobalError().getDefaultMessage()
                    : "Revise los datos del formulario.";

            model.addAttribute("errorReserva", mensaje);
            model.addAttribute("habitaciones", habitacionRepository.findAll());
            model.addAttribute("estados", estadoReservaRepository.findAll());

            if (!nueva) {
                model.addAttribute("huespedes", huespedRepository.findAll());
                return "editar-reserva";
            }

            model.addAttribute("reservas", reservaRepository.findAll());
            model.addAttribute("identificacionHuesped", identificacionHuesped);
            model.addAttribute("nombreHuesped", nombreHuesped);
            model.addAttribute("telefonoHuesped", telefonoHuesped);
            model.addAttribute("correoHuesped", correoHuesped);
            return "reservas";
        }

        if (nombreHuesped != null && !nombreHuesped.isBlank()) {
            String identificacion = identificacionHuesped.trim();

            Huesped huesped = huespedRepository.findAll().stream()
                    .filter(h -> h.getIdentificacion().equalsIgnoreCase(identificacion))
                    .findFirst()
                    .orElseGet(Huesped::new);

            huesped.setIdentificacion(identificacion);
            huesped.setNombre(nombreHuesped.trim());
            huesped.setTelefono(telefonoHuesped != null && !telefonoHuesped.isBlank()
                    ? telefonoHuesped.trim() : null);
            huesped.setCorreo(correoHuesped != null && !correoHuesped.isBlank()
                    ? correoHuesped.trim() : null);

            reserva.setHuesped(huespedRepository.save(huesped));
        }

        reservaRepository.save(reserva);
        return "redirect:/reservas";
    }

    @GetMapping("/editar/{id}")
    public String editarReserva(@PathVariable Integer id,
                                HttpSession session,
                                Model model) {
        if (session.getAttribute("usuarioLogueado") == null) {
            return "redirect:/login";
        }

        Reserva reserva = reservaRepository.findById(id).orElse(new Reserva());
        model.addAttribute("reserva", reserva);
        model.addAttribute("huespedes", huespedRepository.findAll());
        model.addAttribute("habitaciones", habitacionRepository.findAll());
        model.addAttribute("estados", estadoReservaRepository.findAll());
        return "editar-reserva";
    }

    @GetMapping("/eliminar/{id}")
    public String eliminarReserva(@PathVariable Integer id, HttpSession session) {
        if (session.getAttribute("usuarioLogueado") == null) {
            return "redirect:/login";
        }

        try {
            if (reservaRepository.existsById(id)) {
                reservaRepository.deleteById(id);
                reservaRepository.flush();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return "redirect:/reservas";
    }
}