package com.productsmanager.service;

import com.productsmanager.entity.dto.BuyerDto;
import com.productsmanager.entity.dto.OrderDto;
import com.productsmanager.entity.dto.OrderItemDto;
import com.productsmanager.entity.dto.ProductDto;
import com.productsmanager.entity.dto.SupplierDto;
import com.productsmanager.entity.mapper.OrderMapper;
import com.productsmanager.entity.model.Buyer;
import com.productsmanager.entity.model.Order;
import com.productsmanager.entity.model.Product;
import com.productsmanager.entity.model.Supplier;
import com.productsmanager.entity.model.User;
import com.productsmanager.repository.BuyerRepository;
import com.productsmanager.repository.OrderRepository;
import com.productsmanager.repository.ProductRepository;
import com.productsmanager.repository.SupplierRepository;
import com.productsmanager.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.doReturn;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;
    @Mock
    private ProductRepository productRepository;
    @Mock
    private BuyerRepository buyerRepository;
    @Mock
    private SupplierRepository supplierRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private OrderMapper orderMapper;

    @InjectMocks
    private OrderService orderService;

    private User currentUser;
    private Buyer buyer;
    private Supplier supplier;
    private Product product1;
    private Product product2;

    @BeforeEach
    void setUp() {
        

        // Setup entities
        buyer = new Buyer();
        buyer.setId(1L);
        buyer.setName("Comprador Teste");

        supplier = new Supplier();
        supplier.setId(1L);
        supplier.setName("Fornecedor Teste");

        product1 = new Product();
        product1.setId(1L);
        product1.setName("Produto A");
        product1.setPrice(BigDecimal.valueOf(10.00));

        product2 = new Product();
        product2.setId(2L);
        product2.setName("Produto B");
        product2.setPrice(BigDecimal.valueOf(20.00));
    }

    @Test
    void save_ShouldCalculateCorrectTotalValueAndProducts() {
        // Mock current user
        currentUser = new User();
        currentUser.setId(1L);
        currentUser.setEmail("test@example.com");
        SecurityContext securityContext = mock(SecurityContext.class);
        Authentication authentication = mock(Authentication.class);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(currentUser);
        SecurityContextHolder.setContext(securityContext);

        // Mock repository calls
        when(buyerRepository.findById(1L)).thenReturn(Optional.of(buyer));
        when(supplierRepository.findById(1L)).thenReturn(Optional.of(supplier));
        when(productRepository.findById(1L)).thenReturn(Optional.of(product1));
        when(productRepository.findById(2L)).thenReturn(Optional.of(product2));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> {
            Order order = invocation.getArgument(0);
            order.setId(1L);
            return order;
        });

        // Prepare OrderDto
        BuyerDto buyerDto = new BuyerDto();
        buyerDto.setId(1L);

        SupplierDto supplierDto = new SupplierDto();
        supplierDto.setId(1L);

        ProductDto productDto1 = new ProductDto();
        productDto1.setId(1L);

        ProductDto productDto2 = new ProductDto();
        productDto2.setId(2L);

        OrderItemDto item1 = new OrderItemDto();
        item1.setProduct(productDto1);
        item1.setQuantity(2);

        OrderItemDto item2 = new OrderItemDto();
        item2.setProduct(productDto2);
        item2.setQuantity(1);

        OrderDto orderDto = new OrderDto();
        orderDto.setBuyer(buyerDto);
        orderDto.setSupplier(supplierDto);
        orderDto.setItems(Arrays.asList(item1, item2));

        // Mock mapper behavior
        when(orderMapper.toDto(any(Order.class))).thenAnswer(invocation -> {
            Order order = invocation.getArgument(0);
            OrderDto mappedDto = new OrderDto();
            mappedDto.setTotalValue(order.getTotalValue());
            mappedDto.setTotalProducts(order.getTotalProducts());
            return mappedDto;
        });

        // Call the service method
        OrderDto result = orderService.save(orderDto);

        // Assertions
        // Product1: 2 * 10.00 = 20.00
        // Product2: 1 * 20.00 = 20.00
        // Total Value: 40.00
        // Total Products: 2 + 1 = 3
        assertThat(result).isNotNull();
        assertThat(result.getTotalValue()).isEqualTo(BigDecimal.valueOf(40.00));
        assertThat(result.getTotalProducts()).isEqualTo(3);
    }

    @Test
    void toggleOrderStatus_ShouldToggleStatus() {
        // Mock current user
        currentUser = new User();
        currentUser.setId(1L); // Assuming the order is created by user with ID 1
        currentUser.setEmail("test@example.com");
        SecurityContext securityContext = mock(SecurityContext.class);
        Authentication authentication = mock(Authentication.class);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(currentUser);
        SecurityContextHolder.setContext(securityContext);

        // Setup an order with active status true
        Order order = new Order();
        order.setId(1L);
        order.setActive(true);
        order.setUser(currentUser);

        // Mock repository calls
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class))).thenAnswer(i -> i.getArgument(0));

        // Mock mapper behavior
        OrderDto expectedDto = new OrderDto();
        expectedDto.setActive(!order.isActive()); // Expected toggled state
        doReturn(expectedDto).when(orderMapper).toDto(order);

        // Call the service method
        OrderDto result = orderService.toggleOrderStatus(1L);

        // Assertions
        assertThat(result).isNotNull();
        assertThat(result.isActive()).isFalse(); // Should be toggled to false
    }
}
