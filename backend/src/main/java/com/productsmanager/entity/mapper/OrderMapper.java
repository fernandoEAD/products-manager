package com.productsmanager.entity.mapper;


import com.productsmanager.entity.dto.OrderDto;
import com.productsmanager.entity.model.Order;
import com.productsmanager.utils.EntityMapper;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface OrderMapper extends EntityMapper<OrderDto, Order> {
}