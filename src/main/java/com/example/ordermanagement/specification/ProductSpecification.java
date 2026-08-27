package com.example.ordermanagement.specification;

import com.example.ordermanagement.entity.Product;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class ProductSpecification {

    public static Specification<Product> filterProducts(
            String keyword,
            Long categoryId,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Boolean active) {

        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            // Jointure pour éviter le LazyInitializationException ou les requêtes N+1 si besoin,
            // mais ici on fait un fetch joint pour category si on charge les produits.
            // Note: Pour les requêtes count de pagination, CriteriaQuery renvoie un Long et ne supporte pas fetch de la même façon.
            // On peut juste faire un join normal ou criteriaBuilder check.

            if (keyword != null && !keyword.trim().isEmpty()) {
                String wildcardKeyword = "%" + keyword.trim().toLowerCase() + "%";
                
                // On fait une jointure avec Category pour chercher aussi par catégorie
                var categoryJoin = root.join("category", JoinType.LEFT);

                Predicate nameLike = criteriaBuilder.like(criteriaBuilder.lower(root.get("name")), wildcardKeyword);
                Predicate descLike = criteriaBuilder.like(criteriaBuilder.lower(root.get("description")), wildcardKeyword);
                Predicate brandLike = criteriaBuilder.like(criteriaBuilder.lower(root.get("brand")), wildcardKeyword);
                Predicate categoryNameLike = criteriaBuilder.like(criteriaBuilder.lower(categoryJoin.get("name")), wildcardKeyword);

                predicates.add(criteriaBuilder.or(nameLike, descLike, brandLike, categoryNameLike));
            }

            if (categoryId != null) {
                predicates.add(criteriaBuilder.equal(root.get("category").get("id"), categoryId));
            }

            if (minPrice != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("price"), minPrice));
            }

            if (maxPrice != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("price"), maxPrice));
            }

            if (active != null) {
                predicates.add(criteriaBuilder.equal(root.get("active"), active));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}
