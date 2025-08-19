package com.productsmanager.controller;

import com.productsmanager.entity.dto.ProductDto;
import com.productsmanager.entity.model.Product;
import com.productsmanager.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @GetMapping
    @Operation(summary = "Obter todos os produtos")
    public ResponseEntity<Page<Product>> getAllProducts(@Parameter(description = "Buscar pelo nome do produto") @RequestParam(required = false, defaultValue = "") String name, @Parameter(description = "Filtrar por status ativo: true para ativos, false para inativos") @RequestParam(required = false) Boolean active, Pageable pageable) {
        return ResponseEntity.ok(productService.findAll(name, active, pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obter um produto por ID")
    public ResponseEntity<Product> getProductById(@PathVariable Long id) {
        return ResponseEntity.ok(productService.findById(id));
    }

    @PutMapping("/{id}/toggle-status")
    @Operation(summary = "Alternar o status de um produto")
    public ResponseEntity<Product> toggleProductStatus(@PathVariable Long id) {
        return ResponseEntity.ok(productService.toggleProductStatus(id));
    }

    @PostMapping
    @Operation(summary = "Criar um novo produto")
    public ResponseEntity<Product> createProduct(@Valid @RequestBody ProductDto productDto) {
        return ResponseEntity.ok(productService.save(productDto));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar um produto")
    public ResponseEntity<Product> updateProduct(@PathVariable Long id, @Valid @RequestBody ProductDto productDto) {
        return ResponseEntity.ok(productService.update(id, productDto));
    }
}
