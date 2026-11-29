package com.estudiante.hotel_mirador_.repository;

import com.estudiante.hotel_mirador_.model.Habitacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface HabitacionRepository extends JpaRepository<Habitacion, Integer> {

    @Query("""
            select h from Habitacion h
            where upper(h.estado) = 'ACTIVA'
              and not exists (
                  select r.idReserva from Reserva r
                  where r.habitacion = h
                    and upper(r.estadoReserva.nombre) in ('PENDIENTE', 'CONFIRMADA')
                    and r.fechaEntrada < :salida
                    and r.fechaSalida > :entrada
              )
            order by h.codigo
            """)
    List<Habitacion> buscarDisponibles(@Param("entrada") LocalDate entrada,
                                       @Param("salida") LocalDate salida);
}