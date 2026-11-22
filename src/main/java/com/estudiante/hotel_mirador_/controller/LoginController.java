package com.estudiante.hotel_mirador_.controller;

import com.estudiante.hotel_mirador_.model.Reserva;
import com.estudiante.hotel_mirador_.model.Usuario;
import com.estudiante.hotel_mirador_.repository.HabitacionRepository;
import com.estudiante.hotel_mirador_.repository.HuespedRepository;
import com.estudiante.hotel_mirador_.repository.ReservaRepository;
import com.estudiante.hotel_mirador_.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Controller
public class LoginController {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private HabitacionRepository habitacionRepository;

    @Autowired
    private ReservaRepository reservaRepository;

    @Autowired
    private HuespedRepository huespedRepository;

    @GetMapping("/")
    public String mostrarLogin() {
        return "login";
    }

    @PostMapping("/login")
    public String procesarLogin(@RequestParam(required = false) String username,
                                @RequestParam String contrasena,
                                Model model) {
        String userBuscar = (username != null && !username.isEmpty()) ? username : "admin";
        Usuario user = usuarioRepository.findByUsername(userBuscar);

        if (user != null && Boolean.TRUE.equals(user.getActivo()) && user.getPasswordHash().equals(contrasena)) {
            return "redirect:/inicio";
        }

        model.addAttribute("error", "Usuario o contraseña incorrectos");
        return "login";
    }

    @GetMapping("/inicio")
    public String inicio(Model model) {
        long totalHabitaciones = habitacionRepository.count();
        long disponibles = habitacionRepository.findAll().stream()
                .filter(h -> "ACTIVA".equalsIgnoreCase(h.getEstado()))
                .count();

        List<Reserva> reservas = reservaRepository.findAll();
        BigDecimal ingresosConfirmados = calcularIngresos(reservas);

        model.addAttribute("disponibles", disponibles);
        model.addAttribute("totalHabitaciones", totalHabitaciones);
        model.addAttribute("totalReservas", reservas.size());
        model.addAttribute("totalHuespedes", huespedRepository.count());
        model.addAttribute("ingresosConfirmados", ingresosConfirmados);
        model.addAttribute("ultimasReservas", reservas);
        return "inicio";
    }

    @GetMapping("/reportes")
    public String reportes(Model model) {
        List<Reserva> reservas = reservaRepository.findAll();
        long totalHabitaciones = habitacionRepository.count();
        long activas = habitacionRepository.findAll().stream()
                .filter(h -> "ACTIVA".equalsIgnoreCase(h.getEstado()))
                .count();
        long mantenimiento = totalHabitaciones - activas;

        long confirmadas = reservas.stream()
                .filter(r -> "CONFIRMADA".equalsIgnoreCase(r.getEstadoReserva().getNombre()))
                .count();
        long pendientes = reservas.stream()
                .filter(r -> "PENDIENTE".equalsIgnoreCase(r.getEstadoReserva().getNombre()))
                .count();
        long canceladas = reservas.stream()
                .filter(r -> "CANCELADA".equalsIgnoreCase(r.getEstadoReserva().getNombre()))
                .count();

        model.addAttribute("reservas", reservas);
        model.addAttribute("habitaciones", habitacionRepository.findAll());
        model.addAttribute("totalHuespedes", huespedRepository.count());
        model.addAttribute("ingresosConfirmados", calcularIngresos(reservas));
        model.addAttribute("activas", activas);
        model.addAttribute("mantenimiento", mantenimiento);
        model.addAttribute("confirmadas", confirmadas);
        model.addAttribute("pendientes", pendientes);
        model.addAttribute("canceladas", canceladas);
        return "reportes";
    }

    private BigDecimal calcularIngresos(List<Reserva> reservas) {
        BigDecimal total = BigDecimal.ZERO;
        for (Reserva r : reservas) {
            if ("CONFIRMADA".equalsIgnoreCase(r.getEstadoReserva().getNombre())) {
                long noches = ChronoUnit.DAYS.between(r.getFechaEntrada(), r.getFechaSalida());
                if (noches < 1) noches = 1;
                BigDecimal tarifa = r.getHabitacion().getTipoHabitacion().getTarifaBase();
                total = total.add(tarifa.multiply(BigDecimal.valueOf(noches)));
            }
        }
        return total;
    }
}