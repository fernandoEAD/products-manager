package com.productsmanager.controller;

import com.productsmanager.entity.dto.SupplierDto;
import com.productsmanager.entity.model.Supplier;
import com.productsmanager.service.SupplierService;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/suppliers")
public class SupplierController {

    private final SupplierService supplierService;

    public SupplierController(SupplierService supplierService) {
        this.supplierService = supplierService;
    }

    @GetMapping
    @Operation(summary = "Obter todos os fornecedores")
    public ResponseEntity<Page<Supplier>> getAll(@RequestParam(required = false) String name, Pageable pageable) {
        return ResponseEntity.ok(supplierService.getAll(name, pageable));
    }

    @PostMapping
    @Operation(summary = "Criar um novo fornecedor")
    public ResponseEntity<Supplier> create(@RequestBody SupplierDto supplierDto) {
        return new ResponseEntity<>(supplierService.create(supplierDto), HttpStatus.CREATED);
    }
}
