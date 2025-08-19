package com.productsmanager.entity.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ErroDto {
    private String message;
    private String error;
}
