package org.example.dtos;

import java.time.LocalDateTime;
import java.util.List;

public record DashboardResponse(
        long totalOrdenes,
        long ordenesPendientes,
        long unidadesEncargadas,
        long valorSolicitado,
        LocalDateTime inicioPeriodo,
        List<ProductoResumen> productos,
        List<OrdenResponse> ordenesRecientes
) {
    public record ProductoResumen(Long productoId, String nombreProducto, long unidadesEncargadas, Integer stockDisponible) {}
}
