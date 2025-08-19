package com.productsmanager.service;

import com.productsmanager.entity.dto.SupplierDto;
import com.productsmanager.entity.model.Supplier;
import com.productsmanager.repository.SupplierRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SupplierServiceTest {

    @Mock
    private SupplierRepository supplierRepository;

    @InjectMocks
    private SupplierService supplierService;

    private Supplier supplier;

    @BeforeEach
    void setUp() {
        supplier = new Supplier();
        supplier.setId(1L);
        supplier.setName("Fornecedor Teste");
    }

    @Test
    void getAll_ShouldReturnPagedSuppliers_WhenNameIsNotProvided() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Supplier> supplierPage = new PageImpl<>(List.of(supplier));
        when(supplierRepository.findAll(pageable)).thenReturn(supplierPage);

        Page<Supplier> result = supplierService.getAll(null, pageable);

        assertThat(result).isNotNull();
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getName()).isEqualTo("Fornecedor Teste");
    }

    @Test
    void getAll_ShouldReturnFilteredPagedSuppliers_WhenNameIsProvided() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Supplier> supplierPage = new PageImpl<>(List.of(supplier));
        when(supplierRepository.findByNameContainingIgnoreCase("Fornecedor", pageable)).thenReturn(supplierPage);

        Page<Supplier> result = supplierService.getAll("Fornecedor", pageable);

        assertThat(result).isNotNull();
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getName()).isEqualTo("Fornecedor Teste");
    }

    @Test
    void create_ShouldReturnSavedSupplier() {
        SupplierDto supplierDto = new SupplierDto();
        supplierDto.setName("Novo Fornecedor");

        when(supplierRepository.save(any(Supplier.class))).thenAnswer(invocation -> {
            Supplier s = invocation.getArgument(0);
            s.setId(2L);
            return s;
        });

        Supplier result = supplierService.create(supplierDto);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(2L);
        assertThat(result.getName()).isEqualTo("Novo Fornecedor");
    }
}
