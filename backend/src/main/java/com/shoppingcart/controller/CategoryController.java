package com.shoppingcart.controller;

import com.shoppingcart.model.Category;
import com.shoppingcart.service.CategoryService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/categories")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    public List<Category> list() {
        return categoryService.getAll();
    }

    @GetMapping("/{id}")
    public Category get(@PathVariable String id) {
        return categoryService.getById(id);
    }
}
