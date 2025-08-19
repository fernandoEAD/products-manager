package com.productsmanager.entity.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class BuyerDto {
    private Long id;

    @NotBlank(message = "{buyer.name.notblank}")
    private String name;
}
