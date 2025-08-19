package com.productsmanager.entity.mapper;

import com.productsmanager.entity.dto.UserDto;
import com.productsmanager.entity.model.User;
import com.productsmanager.utils.EntityMapper;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper extends EntityMapper<UserDto, User> {
}