package org.example.services;

import org.example.dtos.DashboardResponse;
import org.example.dtos.EncargarRequest;
import org.example.dtos.OrdenResponse;
import org.example.models.Orden;
import org.example.models.OrdenDetalle;
import org.example.models.DashboardPeriodo;
import org.example.models.Producto;
import org.example.models.Usuario;
import org.example.repositories.OrdenRepository;
import org.example.repositories.DashboardPeriodoRepository;
import org.example.repositories.ProductoRepository;
import org.example.repositories.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class OrdenServiceImpl implements OrdenService {
    private final OrdenRepository ordenRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;
    private final DashboardPeriodoRepository dashboardPeriodoRepository;

    public OrdenServiceImpl(OrdenRepository ordenRepository, ProductoRepository productoRepository,
                            UsuarioRepository usuarioRepository, DashboardPeriodoRepository dashboardPeriodoRepository) {
        this.ordenRepository = ordenRepository;
        this.productoRepository = productoRepository;
        this.usuarioRepository = usuarioRepository;
        this.dashboardPeriodoRepository = dashboardPeriodoRepository;
    }

    @Override
    @Transactional
    public OrdenResponse encargar(String username, EncargarRequest request) {
        if (request == null || request.items() == null || request.items().isEmpty()) {
            throw new IllegalArgumentException("El carrito está vacío.");
        }

        Usuario cliente = usuarioRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("No se encontró el cliente de la sesión."));
        Map<Long, Integer> cantidades = new LinkedHashMap<>();
        for (EncargarRequest.Item item : request.items()) {
            if (item == null || item.productoId() == null || item.cantidad() == null || item.cantidad() < 1) {
                throw new IllegalArgumentException("El carrito contiene un producto o cantidad inválida.");
            }
                cantidades.put(item.productoId(), Math.addExact(
                    cantidades.getOrDefault(item.productoId(), 0), item.cantidad()));
        }

        Orden orden = new Orden();
        orden.setCliente(cliente);
        orden.setNombreCliente(cliente.getNombreUsuario());
        orden.setUsernameCliente(cliente.getUsername());
        orden.setEstado("PENDIENTE");
        orden.setCreadoEn(LocalDateTime.now());

        int total = 0;
        for (Map.Entry<Long, Integer> item : cantidades.entrySet()) {
            Producto producto = productoRepository.findByIdForUpdate(item.getKey())
                    .orElseThrow(() -> new IllegalArgumentException("Uno de los productos ya no está disponible."));
            int cantidad = item.getValue();
            int stock = producto.getStockProducto() == null ? 0 : producto.getStockProducto();
            if (stock < cantidad) {
                throw new IllegalArgumentException("Stock insuficiente para " + producto.getNombreProducto()
                        + ". Disponibles: " + stock + ".");
            }

            int subtotal = Math.multiplyExact(producto.getPrecioProducto(), cantidad);
            total = Math.addExact(total, subtotal);
            producto.setStockProducto(stock - cantidad);

            OrdenDetalle detalle = new OrdenDetalle();
            detalle.setIdProducto(producto.getIdProducto());
            detalle.setNombreProducto(producto.getNombreProducto());
            detalle.setCantidad(cantidad);
            detalle.setPrecioUnitario(producto.getPrecioProducto());
            detalle.setSubtotal(subtotal);
            detalle.setEstadoEntrega("PENDIENTE");
            orden.addDetalle(detalle);
        }

        orden.setTotalOrden(total);
        return toResponse(ordenRepository.save(orden));
    }

    @Override
    @Transactional(readOnly = true)
    public DashboardResponse dashboard() {
        List<Orden> ordenes = ordenRepository.findAllByOrderByCreadoEnDesc();
        LocalDateTime inicioPeriodo = obtenerInicioPeriodo();
        List<Orden> ordenesPeriodo = ordenes.stream()
            .filter(orden -> !orden.getCreadoEn().isBefore(inicioPeriodo))
            .toList();
        Map<Long, String> nombres = new LinkedHashMap<>();
        Map<Long, Integer> stockActual = new LinkedHashMap<>();
        productoRepository.findAll().forEach(producto -> {
            nombres.put(producto.getIdProducto(), producto.getNombreProducto());
            stockActual.put(producto.getIdProducto(), producto.getStockProducto() == null ? 0 : producto.getStockProducto());
        });

        Map<Long, Long> unidadesPorProducto = new LinkedHashMap<>();
        long unidades = 0;
        long valorSolicitado = 0;
        long pendientes = 0;
        for (Orden orden : ordenesPeriodo) {
            if ("CANCELADO".equalsIgnoreCase(orden.getEstado())) continue;
            if ("PENDIENTE".equalsIgnoreCase(orden.getEstado())) pendientes++;
            valorSolicitado += orden.getTotalOrden() == null ? 0 : orden.getTotalOrden();
            for (OrdenDetalle detalle : orden.getDetalles()) {
                unidades += detalle.getCantidad();
                unidadesPorProducto.put(detalle.getIdProducto(), unidadesPorProducto.getOrDefault(detalle.getIdProducto(), 0L)
                    + detalle.getCantidad().longValue());
                nombres.putIfAbsent(detalle.getIdProducto(), detalle.getNombreProducto());
                stockActual.putIfAbsent(detalle.getIdProducto(), 0);
            }
        }

        List<DashboardResponse.ProductoResumen> productos = nombres.entrySet().stream()
                .map(entry -> new DashboardResponse.ProductoResumen(entry.getKey(), entry.getValue(),
                        unidadesPorProducto.getOrDefault(entry.getKey(), 0L), stockActual.getOrDefault(entry.getKey(), 0)))
                .sorted((left, right) -> Long.compare(right.unidadesEncargadas(), left.unidadesEncargadas()))
                .toList();
        List<OrdenResponse> recientes = ordenesPeriodo.stream().limit(20).map(this::toResponse).toList();
        return new DashboardResponse(ordenesPeriodo.size(), pendientes, unidades, valorSolicitado,
                inicioPeriodo, productos, recientes);
    }

    @Override
    @Transactional
    public OrdenResponse actualizarEstadoProducto(Long ordenId, Long detalleId, String estado) {
        if (ordenId == null || detalleId == null) {
            throw new IllegalArgumentException("El identificador del encargo y producto es obligatorio.");
        }
        String estadoNuevo = estado == null ? "" : estado.trim().toUpperCase();
        if (!"EN_ENTREGA".equals(estadoNuevo) && !"ENTREGADO".equals(estadoNuevo)) {
            throw new IllegalArgumentException("Estado inválido. Use EN_ENTREGA o ENTREGADO.");
        }
        Orden orden = ordenRepository.findById(ordenId)
                .orElseThrow(() -> new IllegalArgumentException("No se encontró el encargo."));
        OrdenDetalle detalle = orden.getDetalles().stream()
                .filter(item -> item.getIdDetalle().equals(detalleId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("El producto no pertenece a este encargo."));

        String estadoActual = detalle.getEstadoEntrega() == null ? "PENDIENTE" : detalle.getEstadoEntrega();
        boolean transicionValida = ("PENDIENTE".equals(estadoActual) && "EN_ENTREGA".equals(estadoNuevo))
                || ("EN_ENTREGA".equals(estadoActual) && "ENTREGADO".equals(estadoNuevo));
        if (!transicionValida) {
            throw new IllegalArgumentException("El producto debe avanzar primero a entrega y luego marcarse entregado.");
        }
        detalle.setEstadoEntrega(estadoNuevo);
        return toResponse(ordenRepository.save(orden));
    }

    @Override
    @Transactional
    public LocalDateTime reiniciarPeriodoDashboard() {
        DashboardPeriodo periodo = dashboardPeriodoRepository.findById(1L).orElseGet(DashboardPeriodo::new);
        periodo.setId(1L);
        periodo.setInicioPeriodo(LocalDateTime.now());
        return dashboardPeriodoRepository.save(periodo).getInicioPeriodo();
    }

    private LocalDateTime obtenerInicioPeriodo() {
        DashboardPeriodo periodo = dashboardPeriodoRepository.findById(1L).orElse(null);
        return periodo == null || periodo.getInicioPeriodo() == null
            ? LocalDateTime.MIN
            : periodo.getInicioPeriodo();
    }

    private OrdenResponse toResponse(Orden orden) {
        List<OrdenResponse.Detalle> detalles = orden.getDetalles().stream()
                .map(item -> new OrdenResponse.Detalle(item.getIdDetalle(), item.getIdProducto(), item.getNombreProducto(),
                    item.getCantidad(), item.getPrecioUnitario(), item.getSubtotal(),
                    item.getEstadoEntrega() == null ? "PENDIENTE" : item.getEstadoEntrega()))
                .collect(Collectors.toCollection(ArrayList::new));
        return new OrdenResponse(orden.getIdOrden(), orden.getNombreCliente(), orden.getUsernameCliente(),
                orden.getEstado(), orden.getTotalOrden(), orden.getCreadoEn(), detalles);
    }
}
