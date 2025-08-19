package com.productsmanager.service;

import com.productsmanager.entity.dto.BuyerDto;
import com.productsmanager.entity.model.Buyer;
import com.productsmanager.repository.BuyerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BuyerServiceTest {

    @Mock
    private BuyerRepository buyerRepository;

    @InjectMocks
    private BuyerService buyerService;

    private Buyer buyer;

    @BeforeEach
    void setUp() {
        buyer = new Buyer();
        buyer.setId(1L);
        buyer.setName("Comprador Teste");
    }

    @Test
    void getAll_ShouldReturnPagedBuyers_WhenNameIsNotProvided() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Buyer> buyerPage = new PageImpl<>(List.of(buyer));
        when(buyerRepository.findAll(pageable)).thenReturn(buyerPage);

        Page<Buyer> result = buyerService.getAll(null, pageable);

        assertThat(result).isNotNull();
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getName()).isEqualTo("Comprador Teste");
    }

    @Test
    void getAll_ShouldReturnFilteredPagedBuyers_WhenNameIsProvided() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Buyer> buyerPage = new PageImpl<>(List.of(buyer));
        when(buyerRepository.findByNameContainingIgnoreCase("Comprador", pageable)).thenReturn(buyerPage);

        Page<Buyer> result = buyerService.getAll("Comprador", pageable);

        assertThat(result).isNotNull();
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getName()).isEqualTo("Comprador Teste");
    }

    @Test
    void create_ShouldReturnSavedBuyer() {
        BuyerDto buyerDto = new BuyerDto();
        buyerDto.setName("Novo Comprador");

        when(buyerRepository.save(any(Buyer.class))).thenAnswer(invocation -> {
            Buyer b = invocation.getArgument(0);
            b.setId(2L);
            return b;
        });

        Buyer result = buyerService.create(buyerDto);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(2L);
        assertThat(result.getName()).isEqualTo("Novo Comprador");
    }
}