package org.example.dtos;

import java.util.List;

public record EncargarRequest(List<Item> items) {
    public record Item(Long productoId, Integer cantidad) {}
}
