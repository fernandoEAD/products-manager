package com.productsmanager.controller;

import com.productsmanager.entity.dto.BuyerDto;
import com.productsmanager.entity.model.Buyer;
import com.productsmanager.service.BuyerService;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/buyers")
public class BuyerController {

    private final BuyerService buyerService;

    public BuyerController(BuyerService buyerService) {
        this.buyerService = buyerService;
    }

    @GetMapping
    @Operation(summary = "Obter todos os compradores")
    public ResponseEntity<Page<Buyer>> getAll(@RequestParam(required = false) String name, Pageable pageable) {
        return ResponseEntity.ok(buyerService.getAll(name, pageable));
    }

    @PostMapping
    @Operation(summary = "Criar um novo comprador")
    public ResponseEntity<Buyer> create(@RequestBody BuyerDto buyerDto) {
        return new ResponseEntity<>(buyerService.create(buyerDto), HttpStatus.CREATED);
    }
}
