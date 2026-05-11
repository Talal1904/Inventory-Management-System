package com.inventory.service;

import com.inventory.dto.ProductRequestDTO;
import com.inventory.dto.ProductResponseDTO;
import com.inventory.dto.StockChangeRequestDTO;
import com.inventory.entity.Category;
import com.inventory.entity.Product;
import com.inventory.entity.TransactionType;
import com.inventory.exception.CategoryNotFoundException;
import com.inventory.exception.InsufficientStockException;
import com.inventory.exception.ProductNotFoundException;
import com.inventory.factory.ProductFactory;
import com.inventory.manager.InventoryManager;
import com.inventory.repository.CategoryRepository;
import com.inventory.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Service
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final InventoryManager inventoryManager;
    private final ProductFactory productFactory;

    public ProductServiceImpl(
            ProductRepository productRepository,
            CategoryRepository categoryRepository,
            InventoryManager inventoryManager,
            ProductFactory productFactory) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.inventoryManager = inventoryManager;
        this.productFactory = productFactory;
    }

    @Override
    @Transactional
    public ProductResponseDTO create(ProductRequestDTO request) {
        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new CategoryNotFoundException(request.getCategoryId()));

        Product product = request.getProductLine() == null
                ? Product.builder()
                .name(request.getName())
                .description(request.getDescription())
                .price(request.getPrice())
                .quantity(request.getQuantity())
                .reorderLevel(request.getReorderLevel())
                .category(category)
                .build()
                : productFactory.createProduct(
                        request.getProductLine(),
                        request.getName(),
                        request.getDescription(),
                        request.getPrice(),
                        request.getQuantity(),
                        request.getReorderLevel(),
                        category);

        return toDto(productRepository.save(product));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponseDTO> findProducts(String name, Long categoryId) {
        boolean hasName = name != null && !name.isBlank();
        if (categoryId != null && !categoryRepository.existsById(categoryId)) {
            throw new CategoryNotFoundException(categoryId);
        }

        List<Product> products;
        if (!hasName && categoryId == null) {
            products = productRepository.findAll();
        } else if (!hasName) {
            products = productRepository.findByCategory_Id(categoryId);
        } else if (categoryId == null) {
            products = productRepository.findByNameContainingIgnoreCase(name.trim());
        } else {
            products = productRepository.findByNameContainingIgnoreCaseAndCategory_Id(name.trim(), categoryId);
        }

        return products.stream()
                .sorted(Comparator.comparing(
                        p -> p.getName() == null ? "" : p.getName(),
                        String.CASE_INSENSITIVE_ORDER))
                .map(this::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ProductResponseDTO findById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
        return toDto(product);
    }

    @Override
    @Transactional
    public ProductResponseDTO update(Long id, ProductRequestDTO request) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));

        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new CategoryNotFoundException(request.getCategoryId()));

        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setQuantity(request.getQuantity());
        product.setReorderLevel(request.getReorderLevel());
        product.setCategory(category);

        return toDto(productRepository.save(product));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!productRepository.existsById(id)) {
            throw new ProductNotFoundException(id);
        }
        productRepository.deleteById(id);
    }

    @Override
    @Transactional
    public ProductResponseDTO increaseStock(Long productId, StockChangeRequestDTO request) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ProductNotFoundException(productId));
        int amount = request.getQuantity();
        product.setQuantity(product.getQuantity() + amount);
        inventoryManager.recordStockMovement(product, TransactionType.IN, amount);
        return toDto(productRepository.save(product));
    }

    @Override
    @Transactional
    public ProductResponseDTO decreaseStock(Long productId, StockChangeRequestDTO request) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ProductNotFoundException(productId));
        int amount = request.getQuantity();
        int available = product.getQuantity();
        if (available < amount) {
            throw new InsufficientStockException(productId, amount, available);
        }
        product.setQuantity(available - amount);
        inventoryManager.recordStockMovement(product, TransactionType.OUT, amount);
        return toDto(productRepository.save(product));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponseDTO> findLowStock() {
        return inventoryManager.scanLowStock().stream()
                .map(this::toDto)
                .toList();
    }

    private ProductResponseDTO toDto(Product product) {
        return ProductResponseDTO.builder()
                .id(product.getId())
                .name(product.getName())
                .description(product.getDescription())
                .price(product.getPrice())
                .quantity(product.getQuantity())
                .reorderLevel(product.getReorderLevel())
                .createdAt(product.getCreatedAt())
                .updatedAt(product.getUpdatedAt())
                .categoryId(product.getCategory().getId())
                .categoryName(product.getCategory().getName())
                .build();
    }
}
