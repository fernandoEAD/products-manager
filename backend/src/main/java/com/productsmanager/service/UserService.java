package com.productsmanager.service;

import com.productsmanager.entity.dto.UserDto;
import com.productsmanager.entity.model.User;
import com.productsmanager.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    public UserDto me() {
        User currentUser = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        UserDto userDto = new UserDto();
        userDto.setId(currentUser.getId());
        userDto.setUsername(currentUser.getName());
        userDto.setEmail(currentUser.getEmail());
        return userDto;
    }
}