package com.productsmanager.service;

import com.productsmanager.entity.dto.ProductDto;
import com.productsmanager.entity.model.Product;
import com.productsmanager.repository.ProductRepository;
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
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    private Product product;

    @BeforeEach
    void setUp() {
        product = new Product();
        product.setId(1L);
        product.setName("Produto Teste");
        product.setPrice(BigDecimal.valueOf(10.0));
        product.setActive(true);
    }

    @Test
    void findAll_ShouldReturnFilteredProducts() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Product> productPage = new PageImpl<>(List.of(product));
        when(productRepository.findAll(any(Specification.class), any(Pageable.class))).thenReturn(productPage);

        Page<Product> result = productService.findAll("Teste", true, pageable);

        assertThat(result).isNotNull();
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getName()).isEqualTo("Produto Teste");
    }

    @Test
    void findById_ShouldReturnProduct() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        Product result = productService.findById(1L);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
    }

    @Test
    void toggleProductStatus_ShouldToggleStatus() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(productRepository.save(any(Product.class))).thenAnswer(i -> i.getArgument(0));

        Product result = productService.toggleProductStatus(1L);

        assertThat(result.isActive()).isFalse();
    }

    @Test
    void save_ShouldCreateProduct() {
        ProductDto productDto = new ProductDto();
        productDto.setName("Novo Produto");
        productDto.setPrice(BigDecimal.valueOf(20.0));

        when(productRepository.save(any(Product.class))).thenAnswer(i -> {
            Product p = i.getArgument(0);
            p.setId(2L);
            return p;
        });

        Product result = productService.save(productDto);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(2L);
        assertThat(result.getName()).isEqualTo("Novo Produto");
        assertThat(result.getPrice()).isEqualTo(BigDecimal.valueOf(20.0));
        assertThat(result.isActive()).isTrue();
    }

    @Test
    void update_ShouldUpdateProduct() {
        ProductDto productDto = new ProductDto();
        productDto.setName("Produto Atualizado");
        productDto.setPrice(BigDecimal.valueOf(30.0));
        productDto.setActive(false);

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(productRepository.save(any(Product.class))).thenAnswer(i -> i.getArgument(0));

        Product result = productService.update(1L, productDto);

        assertThat(result).isNotNull();
        assertThat(result.getName()).isEqualTo("Produto Atualizado");
        assertThat(result.getPrice()).isEqualTo(BigDecimal.valueOf(30.0));
        assertThat(result.isActive()).isFalse();
    }
}
