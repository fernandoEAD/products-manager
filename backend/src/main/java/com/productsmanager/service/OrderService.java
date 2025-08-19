package com.productsmanager.service;

import com.productsmanager.entity.dto.OrderDto;
import com.productsmanager.entity.dto.OrderItemDto;
import com.productsmanager.entity.mapper.OrderMapper;
import com.productsmanager.entity.model.*;
import com.productsmanager.repository.*;
import com.productsmanager.repository.specification.OrderSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final BuyerRepository buyerRepository;
    private final SupplierRepository supplierRepository;
    private final UserRepository userRepository;
    private final OrderMapper orderMapper;

    @Transactional(readOnly = true)
    public Page<OrderDto> findAll(String search, Pageable pageable) {
        Specification<Order> spec = OrderSpecification.filterBySearchTerm(search);
        Page<Order> ordersPage = orderRepository.findAll(spec, pageable);
        List<OrderDto> dtoList = orderMapper.toDto(ordersPage.getContent());
        return new PageImpl<>(dtoList, pageable, ordersPage.getTotalElements());
    }

    @Transactional
    public OrderDto save(OrderDto orderDto) {
        User currentUser = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        Buyer buyer = buyerRepository.findById(orderDto.getBuyer().getId()).orElseThrow();
        Supplier supplier = supplierRepository.findById(orderDto.getSupplier().getId()).orElseThrow();

        Order order = new Order();
        order.setBuyer(buyer);
        order.setSupplier(supplier);
        order.setUser(currentUser);
        order.setActive(true);

        List<OrderItem> items = new ArrayList<>();
        BigDecimal totalValue = BigDecimal.ZERO;
        Integer totalProducts = 0;

        for (OrderItemDto itemDto : orderDto.getItems()) {
            Product product = productRepository.findById(itemDto.getProduct().getId()).orElseThrow();

            OrderItem orderItem = new OrderItem();
            orderItem.setProduct(product);
            orderItem.setQuantity(itemDto.getQuantity());

            BigDecimal itemValue = product.getPrice().multiply(new BigDecimal(itemDto.getQuantity()));
            orderItem.setValue(itemValue);
            orderItem.setOrder(order);

            items.add(orderItem);
            totalProducts += itemDto.getQuantity();
            totalValue = totalValue.add(itemValue);
        }

        order.setItems(items);
        order.setTotalValue(totalValue);
        order.setTotalProducts(totalProducts);

        orderRepository.save(order);

        return orderMapper.toDto(order);
    }

    @Transactional
    public OrderDto update(Long id, OrderDto orderDto) {
        Order order = orderRepository.findById(id).orElseThrow();
        checkOrderOwnership(order);
        order.setBuyer(buyerRepository.findById(orderDto.getBuyer().getId()).orElseThrow());
        order.setSupplier(supplierRepository.findById(orderDto.getSupplier().getId()).orElseThrow());

        List<OrderItem> updatedItems = new ArrayList<>();
        BigDecimal totalValue = BigDecimal.ZERO;
        Integer totalProducts = 0;

        for (OrderItemDto itemDto : orderDto.getItems()) {
            Product product = productRepository.findById(itemDto.getProduct().getId()).orElseThrow();
            OrderItem orderItem;

            if (itemDto.getId() != null) {
                orderItem = order.getItems().stream().filter(item -> item.getId().equals(itemDto.getId())).findFirst().orElse(new OrderItem());
            } else {
                orderItem = new OrderItem();
            }

            orderItem.setProduct(product);
            orderItem.setQuantity(itemDto.getQuantity());
            BigDecimal itemValue = product.getPrice().multiply(new BigDecimal(itemDto.getQuantity()));
            orderItem.setValue(itemValue);
            orderItem.setOrder(order);

            updatedItems.add(orderItem);
            totalProducts += itemDto.getQuantity();
            totalValue = totalValue.add(itemValue);
        }

        order.getItems().clear();
        order.getItems().addAll(updatedItems);
        order.setTotalValue(totalValue);
        order.setTotalProducts(totalProducts);

        orderRepository.save(order);
        return orderMapper.toDto(order);
    }


    @Transactional
    public OrderDto toggleOrderStatus(Long id) {
        Order order = orderRepository.findById(id).orElseThrow();
        checkOrderOwnership(order);
        order.setActive(!order.isActive());
        return orderMapper.toDto(order);
    }

    private void checkOrderOwnership(Order order) {
        User currentUser = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (!order.getUser().getId().equals(currentUser.getId())) {
            throw new AccessDeniedException("Você não tem permissão para modificar este pedido.");
        }
    }

    @Transactional(readOnly = true)
    public OrderDto findById(Long id) {
        return orderMapper.toDto(orderRepository.findById(id).orElseThrow());
    }
}
