package com.genie.ai.service;

import com.genie.ai.dto.ProductQuery;
import com.genie.ai.entity.Product;
import com.genie.ai.repo.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Handles natural-language e-commerce product queries and catalog operations.
 */
@Service
public class ProductSearchService {

    private static final Logger log = LoggerFactory.getLogger(ProductSearchService.class);
    private static final double DEFAULT_MAX_PRICE = 50000.0;
    private static final Pattern PRICE_PATTERN =
            Pattern.compile("\\b(under|below)\\s*(?:₹|rs\\.?|inr)?\\s*([\\d,]+(?:\\.\\d+)?)", Pattern.CASE_INSENSITIVE);

    private static final Map<String, String> CATEGORY_ALIASES;

    static {
        Map<String, String> aliases = new LinkedHashMap<String, String>();
        aliases.put("washing machine", "Washing machine");
        aliases.put("air conditioner", "Ac");
        aliases.put("refrigerator", "Refrigerator");
        aliases.put("fridge", "Refrigerator");
        aliases.put("television", "Television");
        aliases.put("tv", "Television");
        aliases.put("ac", "Ac");
        CATEGORY_ALIASES = Collections.unmodifiableMap(aliases);
    }

    private final ProductRepository productRepository;

    public ProductSearchService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    /**
     * Checks whether the input looks like a price-filtered product search query.
     */
    public boolean isEcommerceQuery(String userInput) {
        return parseQuery(userInput).isPresent();
    }

    /**
     * Extracts a normalized category and price ceiling from natural-language input.
     */
    public Optional<ProductQuery> parseQuery(String userInput) {
        if (userInput == null || userInput.trim().isEmpty()) {
            return Optional.empty();
        }

        String normalized = userInput.trim().toLowerCase(Locale.ROOT);
        Matcher priceMatcher = PRICE_PATTERN.matcher(normalized);
        if (!priceMatcher.find()) {
            return Optional.empty();
        }

        String detectedCategory = detectCategory(normalized);
        if (detectedCategory == null) {
            return Optional.empty();
        }

        double maxPrice = parsePrice(priceMatcher.group(2));
        return Optional.of(new ProductQuery(detectedCategory, maxPrice));
    }

    /**
     * Executes an e-commerce query and formats the matching products for chat output.
     */
    public String handleQuery(String userInput) {
        Optional<ProductQuery> parsedQuery = parseQuery(userInput);
        if (!parsedQuery.isPresent()) {
            return "Sorry, I couldn't identify the product category or price limit.";
        }

        ProductQuery query = parsedQuery.get();
        List<Product> products = findProductsUnderPrice(query.getCategory(), query.getMaxPrice());
        log.debug("Found {} products for category='{}' under {}", products.size(), query.getCategory(), query.getMaxPrice());

        if (products.isEmpty()) {
            return "No " + query.getCategory() + " found under ₹" + query.getMaxPrice();
        }

        return formatProductsResponse(query.getCategory(), query.getMaxPrice(), products);
    }

    @Cacheable(value = "products", key = "#category.toLowerCase() + ':' + #maxPrice")
    public List<Product> findProductsUnderPrice(String category, double maxPrice) {
        return productRepository.findByCategoryIgnoreCaseAndPriceLessThan(category, maxPrice);
    }

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public Optional<Product> getProductById(Long id) {
        return productRepository.findById(id);
    }

    public List<Product> getProductsByCategory(String category) {
        return productRepository.findByCategoryIgnoreCase(category);
    }

    @CacheEvict(value = "products", allEntries = true)
    public Product saveProduct(Product product) {
        return productRepository.save(product);
    }

    @CacheEvict(value = "products", allEntries = true)
    public boolean deleteProduct(Long id) {
        if (!productRepository.existsById(id)) {
            return false;
        }
        productRepository.deleteById(id);
        return true;
    }

    private String detectCategory(String normalizedInput) {
        for (Map.Entry<String, String> entry : CATEGORY_ALIASES.entrySet()) {
            Pattern wordPattern = Pattern.compile("\\b" + Pattern.quote(entry.getKey()) + "\\b");
            if (wordPattern.matcher(normalizedInput).find()) {
                return entry.getValue();
            }
        }
        return null;
    }

    private double parsePrice(String rawNumber) {
        try {
            return Double.parseDouble(rawNumber.replace(",", ""));
        } catch (NumberFormatException ex) {
            log.warn("Failed to parse price '{}', falling back to default {}", rawNumber, DEFAULT_MAX_PRICE);
            return DEFAULT_MAX_PRICE;
        }
    }

    private String formatProductsResponse(String category, double maxPrice, List<Product> products) {
        StringBuilder response = new StringBuilder("Here are some ")
                .append(category)
                .append("s under ₹")
                .append(maxPrice)
                .append(":");
        for (Product product : products) {
            response.append(" || ")
                    .append(product.getName())
                    .append(" (₹")
                    .append(product.getPrice())
                    .append(")");
        }
        return response.toString();
    }
}
