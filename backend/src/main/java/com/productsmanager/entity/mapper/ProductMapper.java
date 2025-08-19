package com.productsmanager.entity.mapper;

import com.productsmanager.entity.dto.ProductDto;
import com.productsmanager.entity.model.Product;
import com.productsmanager.utils.EntityMapper;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ProductMapper extends EntityMapper<ProductDto, Product > {
}