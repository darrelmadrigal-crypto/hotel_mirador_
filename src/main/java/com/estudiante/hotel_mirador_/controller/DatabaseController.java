package com.estudiante.hotel_mirador_.controller;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DatabaseController {

    private final JdbcTemplate jdbcTemplate;

    public DatabaseController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping("/prueba-db")
    public String pruebaConexion() {

        String db = jdbcTemplate.queryForObject(
                "SELECT DB_NAME()", String.class
        );

        return "Conexión correcta con SQL Server. Base de datos: " + db;
    }
}