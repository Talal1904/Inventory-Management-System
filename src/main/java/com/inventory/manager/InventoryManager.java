package com.inventory.manager;

import com.inventory.entity.InventoryTransaction;
import com.inventory.entity.Product;
import com.inventory.entity.TransactionType;
import com.inventory.repository.InventoryTransactionRepository;
import com.inventory.repository.ProductRepository;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Central place for core inventory operations (stock movement logging, low-stock scan).
 * <p>
 * <b>Singleton pattern:</b> Spring beans use singleton scope by default — the container
 * creates one shared instance. That matches the “single coordinator” intent of the classic
 * Singleton pattern, without hand-written {@code getInstance()} code.
 */
@Component
public class InventoryManager {

    private final ProductRepository productRepository;
    private final InventoryTransactionRepository transactionRepository;

    public InventoryManager(
            ProductRepository productRepository,
            InventoryTransactionRepository transactionRepository) {
        this.productRepository = productRepository;
        this.transactionRepository = transactionRepository;
    }

    /**
     * Low-stock rule: {@code quantity <= reorderLevel} (same as repository query).
     */
    public List<Product> scanLowStock() {
        return productRepository.findLowStockProducts();
    }

    public void recordStockMovement(Product product, TransactionType type, int quantityChanged) {
        InventoryTransaction tx = InventoryTransaction.builder()
                .product(product)
                .type(type)
                .quantityChanged(quantityChanged)
                .build();
        transactionRepository.save(tx);
    }
}
