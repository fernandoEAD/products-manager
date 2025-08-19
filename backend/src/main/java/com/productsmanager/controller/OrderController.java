package com.productsmanager.controller;

import com.productsmanager.entity.dto.OrderDto;
import com.productsmanager.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @GetMapping
    @Operation(summary = "Obter todos os pedidos")
    public ResponseEntity<Page<OrderDto>> getAll(@RequestParam(required = false, defaultValue = "") String search, Pageable pageable) {
        return ResponseEntity.ok(orderService.findAll(search, pageable));
    }

    @PostMapping
    @Operation(summary = "Criar um novo pedido")
    public ResponseEntity<OrderDto> create(@Valid @RequestBody OrderDto orderDto) {
        return ResponseEntity.ok(orderService.save(orderDto));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar um pedido")
    public ResponseEntity<OrderDto> update(@PathVariable Long id, @Valid @RequestBody OrderDto orderDto) {
        return ResponseEntity.ok(orderService.update(id, orderDto));
    }

    @PutMapping("/{id}/toggle-status")
    @Operation(summary = "Alternar o status de um pedido")
    public ResponseEntity<OrderDto> toggleOrderStatus(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.toggleOrderStatus(id));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obter um pedido por ID")
    public ResponseEntity<OrderDto> findById(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.findById(id));
    }
}
