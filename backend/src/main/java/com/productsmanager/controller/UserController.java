package com.productsmanager.controller;

import com.productsmanager.entity.dto.UserDto;
import com.productsmanager.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    @Operation(summary = "Obter informações do utilizador autenticado")
    public ResponseEntity<UserDto> me() {
        return ResponseEntity.ok(userService.me());
    }
}