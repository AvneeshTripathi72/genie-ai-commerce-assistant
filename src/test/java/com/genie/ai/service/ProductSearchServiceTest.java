package com.genie.ai.service;

import com.genie.ai.dto.ProductQuery;
import com.genie.ai.entity.Product;
import com.genie.ai.repo.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductSearchServiceTest {

    @Mock
    private ProductRepository productRepository;

    private ProductSearchService productSearchService;

    @BeforeEach
    void setUp() {
        productSearchService = new ProductSearchService(productRepository);
    }

    @Test
    void parseQuery_recognizesCategoryAliasesAndPrice() {
        Optional<ProductQuery> fridgeQuery = productSearchService.parseQuery("Show me a fridge under 25000");
        assertTrue(fridgeQuery.isPresent());
        assertEquals("Refrigerator", fridgeQuery.get().getCategory());
        assertEquals(25000.0, fridgeQuery.get().getMaxPrice());

        Optional<ProductQuery> tvQuery = productSearchService.parseQuery("Best tv below ₹30,000");
        assertTrue(tvQuery.isPresent());
        assertEquals("Television", tvQuery.get().getCategory());
        assertEquals(30000.0, tvQuery.get().getMaxPrice());

        Optional<ProductQuery> washerQuery = productSearchService.parseQuery("washing machine under 35000");
        assertTrue(washerQuery.isPresent());
        assertEquals("Washing machine", washerQuery.get().getCategory());
        assertEquals(35000.0, washerQuery.get().getMaxPrice());
    }

    @Test
    void parseQuery_doesNotMatchPartialAcSubstring() {
        assertFalse(productSearchService.isEcommerceQuery("black jacket under 2000"));
        assertFalse(productSearchService.isEcommerceQuery("macbook below 90000"));
        assertFalse(productSearchService.isEcommerceQuery("What is artificial intelligence?"));
    }

    @Test
    void handleQuery_returnsFormattedProductsWhenFound() {
        Product tv1 = new Product("Samsung Crystal 43", "Television", 29990.0, "4K Smart TV");
        Product tv2 = new Product("LG UHD 43", "Television", 28500.0, "Smart TV");
        when(productRepository.findByCategoryIgnoreCaseAndPriceLessThan("Television", 35000.0))
                .thenReturn(Arrays.asList(tv1, tv2));

        String reply = productSearchService.handleQuery("tv under 35000");

        assertTrue(reply.contains("Here are some Televisions under ₹35000.0:"));
        assertTrue(reply.contains("Samsung Crystal 43 (₹29990.0)"));
        assertTrue(reply.contains("LG UHD 43 (₹28500.0)"));
        verify(productRepository).findByCategoryIgnoreCaseAndPriceLessThan("Television", 35000.0);
    }

    @Test
    void handleQuery_returnsNotFoundMessageWhenEmpty() {
        when(productRepository.findByCategoryIgnoreCaseAndPriceLessThan("Ac", 10000.0))
                .thenReturn(Collections.<Product>emptyList());

        String reply = productSearchService.handleQuery("ac under 10000");

        assertEquals("No Ac found under ₹10000.0", reply);
    }
}
