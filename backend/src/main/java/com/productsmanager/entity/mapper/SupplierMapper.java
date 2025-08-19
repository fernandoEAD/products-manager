package com.productsmanager.entity.mapper;

import com.productsmanager.entity.dto.SupplierDto;
import com.productsmanager.entity.model.Supplier;
import com.productsmanager.utils.EntityMapper;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface SupplierMapper extends EntityMapper<SupplierDto, Supplier> {
}
