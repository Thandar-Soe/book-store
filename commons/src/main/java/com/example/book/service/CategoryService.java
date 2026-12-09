package com.example.book.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.book.domain.Category;
import com.example.book.repository.CategoryRepository;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public List<Category> findAll() {
        return categoryRepository.findAll();
    }
}
