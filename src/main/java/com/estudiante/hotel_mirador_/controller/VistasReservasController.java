package com.estudiante.hotel_mirador_.controller;

import com.estudiante.hotel_mirador_.model.Reserva;
import com.estudiante.hotel_mirador_.repository.HuespedRepository;
import com.estudiante.hotel_mirador_.repository.ReservaRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.TreeMap;
import java.util.stream.Collectors;

@Controller
public class VistasReservasController {

    private final ReservaRepository reservas;
    private final HuespedRepository huespedes;

    public VistasReservasController(ReservaRepository reservas, HuespedRepository huespedes) {
        this.reservas = reservas;
        this.huespedes = huespedes;
    }

    @GetMapping("/reservas/detalle/{id}")
    public String detalle(@PathVariable("id") Integer id, HttpSession session, Model model) {
        if (!tieneSesion(session)) {
            return "redirect:/login";
        }

        Reserva reserva = reservas.findById(id).orElse(null);
        if (reserva == null) {
            return "redirect:/reservas";
        }

        model.addAttribute("reserva", reserva);
        model.addAttribute("noches", noches(reserva));
        model.addAttribute("totalEstimado", total(reserva));
        return "detalle-reserva";
    }

    @GetMapping("/huespedes/{id}/historial")
    public String historial(@PathVariable("id") Integer id, HttpSession session, Model model) {
        if (!tieneSesion(session)) {
            return "redirect:/login";
        }

        var huesped = huespedes.findById(id).orElse(null);
        if (huesped == null) {
            return "redirect:/huespedes";
        }

        var historial = reservas.findAll().stream()
                .filter(reserva -> id.equals(reserva.getHuesped().getIdHuesped()))
                .sorted(Comparator.comparing(Reserva::getFechaEntrada).reversed())
                .toList();

        model.addAttribute("huesped", huesped);
        model.addAttribute("reservas", historial);
        return "historial-huesped";
    }

    @GetMapping("/reservas/calendario")
    public String calendario(@RequestParam(name = "mes", required = false) String mes,
                             HttpSession session, Model model) {
        if (!tieneSesion(session)) {
            return "redirect:/login";
        }

        if (mes != null && !mes.matches("[1-9][0-9]{3}-(0[1-9]|1[0-2])")) {
            return "redirect:/reservas/calendario";
        }

        YearMonth periodo = mes == null ? YearMonth.now() : YearMonth.parse(mes);
        LocalDate primero = periodo.atDay(1);
        LocalDate siguiente = periodo.plusMonths(1).atDay(1);
        LocalDate inicioCuadricula = primero.minusDays(primero.getDayOfWeek().getValue() - 1);

        var reservasDelMes = reservas.findAll().stream()
                .filter(r -> r.getFechaEntrada().isBefore(siguiente)
                        && r.getFechaSalida().isAfter(primero))
                .sorted(Comparator.comparing(Reserva::getFechaEntrada))
                .toList();

        int cantidadCeldas = primero.getDayOfWeek().getValue() - 1 + periodo.lengthOfMonth();
        int cantidadSemanas = (cantidadCeldas + 6) / 7;
        var dias = java.util.stream.IntStream.range(0, cantidadSemanas * 7)
                .mapToObj(inicioCuadricula::plusDays)
                .map(fecha -> new DiaCalendario(
                        fecha.getDayOfMonth(),
                        YearMonth.from(fecha).equals(periodo),
                        reservasDelMes.stream()
                                .filter(r -> !fecha.isBefore(r.getFechaEntrada())
                                        && fecha.isBefore(r.getFechaSalida()))
                                .toList()))
                .toList();

        model.addAttribute("mes", periodo.toString());
        model.addAttribute("dias", dias);
        return "calendario-reservas";
    }

    @GetMapping({"/estadisticas", "/estadisticas/reporte"})
    public String estadisticas(
            @RequestParam(name = "desde", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(name = "hasta", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            jakarta.servlet.http.HttpServletRequest request,
            HttpSession session, Model model) {

        if (!tieneSesion(session)) {
            return "redirect:/login";
        }
        if (!esAdmin(session)) {
            return "redirect:/inicio?error=sin_permiso";
        }

        boolean rangoInvalido = desde != null && hasta != null && hasta.isBefore(desde);
        List<Reserva> resultados = rangoInvalido ? List.of() : reservas.findAll().stream()
                .filter(r -> desde == null || !r.getFechaEntrada().isBefore(desde))
                .filter(r -> hasta == null || !r.getFechaEntrada().isAfter(hasta))
                .sorted(Comparator.comparing(Reserva::getFechaEntrada))
                .toList();

        var porEstado = new TreeMap<String, Long>();
        porEstado.put("CONFIRMADA", 0L);
        porEstado.put("PENDIENTE", 0L);
        porEstado.put("CANCELADA", 0L);

        for (Reserva reserva : resultados) {
            String estado = reserva.getEstadoReserva().getNombre().toUpperCase(Locale.ROOT);
            porEstado.merge(estado, 1L, Long::sum);
        }

        var porHabitacion = resultados.stream()
                .filter(r -> !"CANCELADA".equalsIgnoreCase(r.getEstadoReserva().getNombre()))
                .collect(Collectors.groupingBy(r -> r.getHabitacion().getCodigo(), Collectors.counting()))
                .entrySet().stream()
                .sorted(java.util.Map.Entry.<String, Long>comparingByValue().reversed()
                        .thenComparing(java.util.Map.Entry.comparingByKey()))
                .toList();

        BigDecimal ingresos = resultados.stream()
                .filter(r -> "CONFIRMADA".equalsIgnoreCase(r.getEstadoReserva().getNombre()))
                .map(this::total)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        model.addAttribute("desde", desde);
        model.addAttribute("hasta", hasta);
        model.addAttribute("rangoInvalido", rangoInvalido);
        model.addAttribute("reservas", resultados);
        model.addAttribute("porEstado", porEstado);
        model.addAttribute("porHabitacion", porHabitacion);
        model.addAttribute("ingresos", ingresos);

        return request.getServletPath().equals("/estadisticas/reporte")
                ? "reporte-pdf" : "estadisticas";
    }

    private boolean tieneSesion(HttpSession session) {
        return session.getAttribute("usuarioLogueado") != null;
    }

    private boolean esAdmin(HttpSession session) {
        Object atributo = session.getAttribute("rolUsuario");
        String rol = atributo == null ? "" : atributo.toString().trim();
        return "ADMIN".equalsIgnoreCase(rol) || "ADMINISTRADOR".equalsIgnoreCase(rol);
    }

    private long noches(Reserva reserva) {
        return ChronoUnit.DAYS.between(reserva.getFechaEntrada(), reserva.getFechaSalida());
    }

    private BigDecimal total(Reserva reserva) {
        return reserva.getHabitacion().getTipoHabitacion().getTarifaBase()
                .multiply(BigDecimal.valueOf(noches(reserva)));
    }

    public record DiaCalendario(int numero, boolean delMes, List<Reserva> reservas) {}
}