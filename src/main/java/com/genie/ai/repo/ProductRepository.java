package com.genie.ai.repo;

import com.genie.ai.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Spring Data JPA repository for {@link Product} entities.
 */
@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findByCategoryAndPriceLessThan(String category, double price);

    List<Product> findByCategoryIgnoreCaseAndPriceLessThan(String category, double price);

    List<Product> findByCategoryIgnoreCase(String category);
}
