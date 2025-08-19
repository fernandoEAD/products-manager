package com.productsmanager.service;

import com.productsmanager.entity.dto.BuyerDto;
import com.productsmanager.entity.model.Buyer;
import com.productsmanager.repository.BuyerRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class BuyerService {

    private final BuyerRepository buyerRepository;

    public BuyerService(BuyerRepository buyerRepository) {
        this.buyerRepository = buyerRepository;
    }

    public Page<Buyer> getAll(String name, Pageable pageable) {
        if (StringUtils.hasText(name)) {
            return buyerRepository.findByNameContainingIgnoreCase(name, pageable);
        }
        return buyerRepository.findAll(pageable);
    }

    public Buyer create(BuyerDto buyerDto) {
        Buyer buyer = new Buyer();
        buyer.setName(buyerDto.getName());
        return buyerRepository.save(buyer);
    }
}
