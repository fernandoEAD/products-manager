package com.productsmanager.config;

import com.productsmanager.entity.model.Buyer;
import com.productsmanager.entity.model.Supplier;
import com.productsmanager.repository.BuyerRepository;
import com.productsmanager.repository.SupplierRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class Seeder implements CommandLineRunner {

    private final BuyerRepository buyerRepository;
    private final SupplierRepository supplierRepository;

    @Override
    public void run(String... args) throws Exception {
        seedBuyers();
        seedSuppliers();
    }

    private void seedBuyers() {
        if (buyerRepository.count() == 0) {
            log.info("Populando compradores");
            List<Buyer> buyers = List.of(
                    createBuyer("João Silva"),
                    createBuyer("Maria Oliveira"),
                    createBuyer("Pedro Souza"),
                    createBuyer("Ana Santos"),
                    createBuyer("Lucas Almeida"),
                    createBuyer("Mariana Costa")
            );
            buyerRepository.saveAll(buyers);
        }
    }

    private void seedSuppliers() {
        if (supplierRepository.count() == 0) {
            log.info("Populando fornecedores");
            List<Supplier> suppliers = List.of(
                    createSupplier("Soluções Tecnológicas Ltda."),
                    createSupplier("Comércio Global S.A."),
                    createSupplier("Logística Inovadora S.A."),
                    createSupplier("Tecnologia e Soluções S.A."),
                    createSupplier("InovaTech S.A.")
            );
            supplierRepository.saveAll(suppliers);
        }
    }

    private Buyer createBuyer(String name) {
        Buyer buyer = new Buyer();
        buyer.setName(name);
        return buyer;
    }

    private Supplier createSupplier(String name) {
        Supplier supplier = new Supplier();
        supplier.setName(name);
        return supplier;
    }
}