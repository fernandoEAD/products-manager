package com.productsmanager.entity.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

@Data
public class RegisterDto {
    @NotNull(message = "{user.username.notnull}")
    @Length(min = 3, message = "{user.username.length}")
    private String username;

    @NotNull(message = "{user.email.notnull}")
    @Email(message = "{user.email.invalid}")
    private String email;

    @NotNull(message = "{user.password.notnull}")
    @Length(min = 8, message = "{user.password.length}")
    private String password;
}
