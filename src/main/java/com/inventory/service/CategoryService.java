package com.inventory.service;

import com.inventory.dto.CategoryDTO;

import java.util.List;

public interface CategoryService {

    CategoryDTO create(CategoryDTO dto);

    List<CategoryDTO> findAll();
}
