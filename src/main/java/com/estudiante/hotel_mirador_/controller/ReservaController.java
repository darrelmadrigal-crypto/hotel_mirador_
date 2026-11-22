package com.estudiante.hotel_mirador_.controller;

import com.estudiante.hotel_mirador_.model.Huesped;
import com.estudiante.hotel_mirador_.model.Reserva;
import com.estudiante.hotel_mirador_.repository.EstadoReservaRepository;
import com.estudiante.hotel_mirador_.repository.HabitacionRepository;
import com.estudiante.hotel_mirador_.repository.HuespedRepository;
import com.estudiante.hotel_mirador_.repository.ReservaRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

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

    // LISTAR RESERVAS Y CARGAR FORMULARIO
    @GetMapping
    public String listarReservas(HttpSession session, Model model) {
        if (session.getAttribute("usuarioLogueado") == null) return "redirect:/login";

        model.addAttribute("reservas", reservaRepository.findAll());
        model.addAttribute("habitaciones", habitacionRepository.findAll());
        model.addAttribute("estados", estadoReservaRepository.findAll());
        model.addAttribute("reserva", new Reserva());
        return "reservas";
    }

    // GUARDAR NUEVA RESERVA ESCRIBIENDO EL HUÉSPED DIRECTAMENTE
    @PostMapping("/guardar")
    public String guardarReserva(@ModelAttribute Reserva reserva,
                                 @RequestParam(required = false) String identificacionHuesped,
                                 @RequestParam(required = false) String nombreHuesped,
                                 @RequestParam(required = false) String telefonoHuesped,
                                 @RequestParam(required = false) String correoHuesped,
                                 HttpSession session) {
        if (session.getAttribute("usuarioLogueado") == null) return "redirect:/login";

        if (nombreHuesped != null && !nombreHuesped.trim().isEmpty()) {
            String idBuscar = identificacionHuesped.trim();

            Huesped huesped = huespedRepository.findAll().stream()
                    .filter(h -> h.getIdentificacion().equalsIgnoreCase(idBuscar))
                    .findFirst()
                    .orElseGet(Huesped::new);

            huesped.setIdentificacion(idBuscar);
            huesped.setNombre(nombreHuesped.trim());
            huesped.setTelefono((telefonoHuesped != null && !telefonoHuesped.trim().isEmpty()) ? telefonoHuesped.trim() : null);
            huesped.setCorreo((correoHuesped != null && !correoHuesped.trim().isEmpty()) ? correoHuesped.trim() : null);

            Huesped huespedGuardado = huespedRepository.save(huesped);
            reserva.setHuesped(huespedGuardado);
        }

        reservaRepository.save(reserva);
        return "redirect:/reservas";
    }

    // ABRIR PANTALLA DE EDICIÓN
    @GetMapping("/editar/{id}")
    public String editarReserva(@PathVariable Integer id, HttpSession session, Model model) {
        if (session.getAttribute("usuarioLogueado") == null) return "redirect:/login";

        Reserva reserva = reservaRepository.findById(id).orElse(new Reserva());
        model.addAttribute("reserva", reserva);
        model.addAttribute("huespedes", huespedRepository.findAll());
        model.addAttribute("habitaciones", habitacionRepository.findAll());
        model.addAttribute("estados", estadoReservaRepository.findAll());
        return "editar-reserva";
    }

    // ELIMINAR RESERVA
    @GetMapping("/eliminar/{id}")
    public String eliminarReserva(@PathVariable Integer id, HttpSession session) {
        if (session.getAttribute("usuarioLogueado") == null) return "redirect:/login";

        try {
            if (reservaRepository.existsById(id)) {
                reservaRepository.deleteById(id);
                reservaRepository.flush();
                System.out.println("Reserva eliminada con ID: " + id);
            } else {
                System.out.println("No existe reserva con ID: " + id);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return "redirect:/reservas";
    }
}