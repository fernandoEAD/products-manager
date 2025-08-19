package com.productsmanager.entity.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class ProductDto {

    private Long id;

    @NotBlank(message = "{product.name.notblank}")
    private String name;

    @NotNull(message = "{product.price.notnull}")
    @Positive(message = "{product.price.positive}")
    private BigDecimal price;

    private boolean active;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
