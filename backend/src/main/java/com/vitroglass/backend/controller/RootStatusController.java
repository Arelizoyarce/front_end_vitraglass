package com.vitroglass.backend.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.OffsetDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
public class RootStatusController {

    @GetMapping({"/", "/api"})
    public ResponseEntity<Map<String, Object>> status() {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("servicio", "VitraGlass Backend API");
        body.put("estado", "OPERATIVO");
        body.put("version", "1.0.0");
        body.put("timestamp", OffsetDateTime.now().toString());
        body.put("healthcheck", "/actuator/health");
        body.put("autenticacion", "POST /api/auth/login (JWT Bearer)");
        return ResponseEntity.ok(body);
    }
}
