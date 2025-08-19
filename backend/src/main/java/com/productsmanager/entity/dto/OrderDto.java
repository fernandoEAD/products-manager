package com.productsmanager.entity.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class OrderDto {

    private Long id;

    @NotNull
    private BuyerDto buyer;

    @NotNull
    private SupplierDto supplier;

    @NotNull
    private List<OrderItemDto> items;

    private BigDecimal totalValue;

    private Integer totalProducts;

    private UserDto user;

    private boolean active;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
