package org.example.services;

import org.example.dtos.DashboardResponse;
import org.example.dtos.EncargarRequest;
import org.example.dtos.OrdenResponse;

import java.time.LocalDateTime;

public interface OrdenService {
    OrdenResponse encargar(String username, EncargarRequest request);
    DashboardResponse dashboard();
    OrdenResponse actualizarEstadoProducto(Long ordenId, Long detalleId, String estado);
    LocalDateTime reiniciarPeriodoDashboard();
}
