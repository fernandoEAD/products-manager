package com.productsmanager.entity.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class SupplierDto {
    private Long id;

    @NotBlank(message = "{supplier.name.notblank}")
    private String name;
}
