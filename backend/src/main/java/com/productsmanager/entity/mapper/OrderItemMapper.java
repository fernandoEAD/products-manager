package com.productsmanager.entity.mapper;


import com.productsmanager.entity.dto.OrderItemDto;
import com.productsmanager.entity.model.OrderItem;
import com.productsmanager.utils.EntityMapper;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface OrderItemMapper extends EntityMapper<OrderItemDto, OrderItem> {
}