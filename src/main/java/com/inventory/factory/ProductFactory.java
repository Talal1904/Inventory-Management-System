package com.inventory.factory;

import com.inventory.entity.Category;
import com.inventory.entity.Product;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Factory pattern: builds {@link Product} instances with light type-specific defaults
 * (tagged description) so creation rules stay in one place.
 */
@Component
public class ProductFactory {

    public Product createProduct(
            ProductLine line,
            String name,
            String description,
            BigDecimal price,
            int quantity,
            int reorderLevel,
            Category category) {

        String prefix = switch (line) {
            case ELECTRONICS -> "[Electronics]";
            case GROCERY -> "[Grocery]";
            case FURNITURE -> "[Furniture]";
        };

        String body = (description == null || description.isBlank()) ? "" : description.trim();
        String fullDescription = body.isEmpty() ? prefix : prefix + " " + body;

        return Product.builder()
                .name(name)
                .description(fullDescription)
                .price(price)
                .quantity(quantity)
                .reorderLevel(reorderLevel)
                .category(category)
                .build();
    }
}
