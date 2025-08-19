package com.productsmanager.entity.mapper;

import com.productsmanager.entity.dto.BuyerDto;
import com.productsmanager.entity.model.Buyer;
import com.productsmanager.utils.EntityMapper;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface BuyerMapper extends EntityMapper<BuyerDto, Buyer> {
}