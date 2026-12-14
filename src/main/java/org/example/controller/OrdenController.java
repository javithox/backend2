package org.example.controller;

import org.example.dtos.DashboardResponse;
import org.example.dtos.EncargarRequest;
import org.example.dtos.EstadoProductoRequest;
import org.example.dtos.OrdenResponse;
import org.example.services.OrdenService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class OrdenController {
    private final OrdenService ordenService;

    public OrdenController(OrdenService ordenService) {
        this.ordenService = ordenService;
    }

    @PostMapping("/ordenes/encargar")
    public ResponseEntity<?> encargar(@RequestBody EncargarRequest request, Authentication authentication) {
        try {
            OrdenResponse orden = ordenService.encargar(authentication.getName(), request);
            return ResponseEntity.status(HttpStatus.CREATED).body(orden);
        } catch (IllegalArgumentException | ArithmeticException exception) {
            return ResponseEntity.badRequest().body(Map.of("message", exception.getMessage()));
        }
    }

    @GetMapping("/admin/dashboard")
    public DashboardResponse dashboard() {
        return ordenService.dashboard();
    }

    @PatchMapping("/admin/ordenes/{ordenId}/productos/{detalleId}/estado")
    public ResponseEntity<?> actualizarEstadoProducto(@PathVariable Long ordenId, @PathVariable Long detalleId,
                                                       @RequestBody EstadoProductoRequest request) {
        try {
            return ResponseEntity.ok(ordenService.actualizarEstadoProducto(ordenId, detalleId,
                    request == null ? null : request.estado()));
        } catch (IllegalArgumentException exception) {
            return ResponseEntity.badRequest().body(Map.of("message", exception.getMessage()));
        }
    }

    @PostMapping("/admin/dashboard/reiniciar-periodo")
    public Map<String, Object> reiniciarPeriodoDashboard() {
        return Map.of("inicioPeriodo", ordenService.reiniciarPeriodoDashboard(),
                "message", "Período del dashboard reiniciado. El historial de encargos se conserva.");
    }
}
