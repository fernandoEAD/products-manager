package com.productsmanager.service;

import com.productsmanager.entity.dto.SupplierDto;
import com.productsmanager.entity.model.Supplier;
import com.productsmanager.repository.SupplierRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class SupplierService {

    private final SupplierRepository supplierRepository;

    public SupplierService(SupplierRepository supplierRepository) {
        this.supplierRepository = supplierRepository;
    }

    public Page<Supplier> getAll(String name, Pageable pageable) {
        if (StringUtils.hasText(name)) {
            return supplierRepository.findByNameContainingIgnoreCase(name, pageable);
        }
        return supplierRepository.findAll(pageable);
    }

    public Supplier create(SupplierDto supplierDto) {
        Supplier supplier = new Supplier();
        supplier.setName(supplierDto.getName());
        return supplierRepository.save(supplier);
    }
}
