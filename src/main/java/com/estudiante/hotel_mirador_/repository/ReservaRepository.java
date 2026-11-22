package com.estudiante.hotel_mirador_.repository;

import com.estudiante.hotel_mirador_.model.Reserva;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReservaRepository extends JpaRepository<Reserva, Integer> {
}