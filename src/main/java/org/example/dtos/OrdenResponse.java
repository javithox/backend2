package org.example.dtos;

import java.time.LocalDateTime;
import java.util.List;

public record OrdenResponse(
        Long idOrden,
        String cliente,
        String usernameCliente,
        String estado,
        Integer total,
        LocalDateTime creadoEn,
        List<Detalle> productos
) {
    public record Detalle(Long detalleId, Long productoId, String nombreProducto, Integer cantidad,
                          Integer precioUnitario, Integer subtotal, String estadoEntrega) {}
}
