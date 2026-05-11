package com.inventory.controller;

import com.inventory.dto.ProductRequestDTO;
import com.inventory.dto.ProductResponseDTO;
import com.inventory.dto.StockChangeRequestDTO;
import com.inventory.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductResponseDTO create(@Valid @RequestBody ProductRequestDTO request) {
        return productService.create(request);
    }

    @GetMapping
    public List<ProductResponseDTO> list(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Long categoryId) {
        return productService.findProducts(name, categoryId);
    }

    @GetMapping("/low-stock")
    public List<ProductResponseDTO> lowStock() {
        return productService.findLowStock();
    }

    @GetMapping("/{id:\\d+}")
    public ProductResponseDTO getById(@PathVariable Long id) {
        return productService.findById(id);
    }

    @PostMapping("/{id:\\d+}/increase")
    public ProductResponseDTO increaseStock(
            @PathVariable Long id,
            @Valid @RequestBody StockChangeRequestDTO request) {
        return productService.increaseStock(id, request);
    }

    @PostMapping("/{id:\\d+}/decrease")
    public ProductResponseDTO decreaseStock(
            @PathVariable Long id,
            @Valid @RequestBody StockChangeRequestDTO request) {
        return productService.decreaseStock(id, request);
    }

    @PutMapping("/{id:\\d+}")
    public ProductResponseDTO update(@PathVariable Long id, @Valid @RequestBody ProductRequestDTO request) {
        return productService.update(id, request);
    }

    @DeleteMapping("/{id:\\d+}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        productService.delete(id);
    }
}
