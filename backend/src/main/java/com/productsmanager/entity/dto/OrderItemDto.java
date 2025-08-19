package com.productsmanager.entity.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class OrderItemDto {
    private Long id;

    @NotNull(message = "{order.item.productid.notnull}")
    private ProductDto product;

    @NotNull(message = "{order.item.quantity.notnull}")
    @Positive(message = "{order.item.quantity.positive}")
    private Integer quantity;
}
