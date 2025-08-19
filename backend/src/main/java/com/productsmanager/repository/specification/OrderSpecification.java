package com.productsmanager.repository.specification;

import com.productsmanager.entity.model.Order;
import com.productsmanager.entity.model.OrderItem;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;


public class OrderSpecification {

    public static Specification<Order> filterBySearchTerm(String searchTerm) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (StringUtils.hasText(searchTerm)) {
                String lowerSearchTerm = "%" + searchTerm.toLowerCase() + "%";

                Predicate buyerNamePredicate = criteriaBuilder.like(criteriaBuilder.lower(root.get("buyer").get("name")), lowerSearchTerm);
                predicates.add(buyerNamePredicate);

                Predicate supplierNamePredicate = criteriaBuilder.like(criteriaBuilder.lower(root.get("supplier").get("name")), lowerSearchTerm);
                predicates.add(supplierNamePredicate);

                Join<Order, OrderItem> orderItemsJoin = root.join("items", JoinType.INNER);
                Predicate productNamePredicate = criteriaBuilder.like(criteriaBuilder.lower(orderItemsJoin.get("product").get("name")), lowerSearchTerm);
                predicates.add(productNamePredicate);

                return criteriaBuilder.or(predicates.toArray(new Predicate[0]));
            }

            return null;
        };
    }
}
