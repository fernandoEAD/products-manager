package com.productsmanager.exception;

import lombok.Getter;
import lombok.Setter;

@Getter
public class ProductManagerException extends RuntimeException{

    private final String messageKey;

    public ProductManagerException(String messageKey) {
        this.messageKey = messageKey;
    }
}
