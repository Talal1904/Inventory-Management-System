package com.inventory.service;

import com.inventory.dto.ProductRequestDTO;
import com.inventory.dto.ProductResponseDTO;
import com.inventory.dto.StockChangeRequestDTO;

import java.util.List;

public interface ProductService {

    ProductResponseDTO create(ProductRequestDTO request);

    /**
     * List products, optionally filtered by name (contains, case-insensitive) and/or category id.
     */
    List<ProductResponseDTO> findProducts(String name, Long categoryId);

    ProductResponseDTO findById(Long id);

    ProductResponseDTO update(Long id, ProductRequestDTO request);

    void delete(Long id);

    ProductResponseDTO increaseStock(Long productId, StockChangeRequestDTO request);

    ProductResponseDTO decreaseStock(Long productId, StockChangeRequestDTO request);

    List<ProductResponseDTO> findLowStock();
}
