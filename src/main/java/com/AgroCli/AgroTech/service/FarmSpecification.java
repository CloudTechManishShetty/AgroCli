package com.AgroCli.AgroTech.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.jpa.domain.Specification;
import jakarta.persistence.criteria.Predicate;

import com.AgroCli.AgroTech.model.Farms;

public class FarmSpecification {
    public static Specification<Farms> findByCriteria(String state, String district, String farmType) {
        
        return (root, query, criteriaBuilder) -> {
            
            List<Predicate> predicates = new ArrayList<>();

            // 1. Add 'state' filter if it's provided
            if (state != null && !state.isEmpty()) {
                // Creates: ... AND lower(state) = lower('Maharashtra')
                predicates.add(criteriaBuilder.equal(
                    criteriaBuilder.lower(root.get("state")), 
                    state.toLowerCase()
                ));
            }

            // 2. Add 'farmType' filter if it's provided
            if (farmType != null && !farmType.isEmpty()) {
                // Creates: ... AND lower(cropType) = lower('Rice')
                predicates.add(criteriaBuilder.equal(
                    // Make sure your Farm model has a field named "cropType"
                    criteriaBuilder.lower(root.get("cropType")), 
                    farmType.toLowerCase()
                ));
            }

            // 3. Add 'district' filter if it's provided
            if (district != null && !district.isEmpty()) {
                // Creates: ... AND lower(district) LIKE '%pune%'
                predicates.add(criteriaBuilder.like(
                    criteriaBuilder.lower(root.get("district")), 
                    "%" + district.toLowerCase() + "%"
                ));
            }

            // Combines all the 'AND' clauses
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}
