package com.productsmanager.service;

import com.productsmanager.entity.dto.ProductDto;
import com.productsmanager.entity.model.Product;
import com.productsmanager.repository.ProductRepository;
import com.productsmanager.repository.specification.ProductSpecification;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    @Transactional(readOnly = true)
    public Page<Product> findAll(String name, Boolean active, Pageable pageable) {
        Specification<Product> spec = ProductSpecification.filterBy(name, active);
        return productRepository.findAll(spec, pageable);
    }

    @Transactional(readOnly = true)
    public Product findById(Long id) {
        return productRepository.findById(id).orElseThrow();
    }

    @Transactional
    public Product toggleProductStatus(Long id) {
        Product product = productRepository.findById(id).orElseThrow();
        product.setActive(!product.isActive());
        return productRepository.save(product);
    }

    @Transactional
    public Product save(ProductDto productDto) {
        Product product = new Product();
        product.setName(productDto.getName());
        product.setPrice(productDto.getPrice());
        product.setActive(true);
        return productRepository.save(product);
    }

    @Transactional
    public Product update(Long id, ProductDto productDto) {
        Product product = productRepository.findById(id).orElseThrow();
        product.setName(productDto.getName());
        product.setPrice(productDto.getPrice());
        product.setActive(productDto.isActive());
        return productRepository.save(product);
    }
}
