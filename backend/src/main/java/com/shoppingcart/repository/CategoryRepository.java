package com.shoppingcart.repository;

import com.shoppingcart.mapper.CategoryRowMapper;
import com.shoppingcart.model.Category;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class CategoryRepository {

    private final NamedParameterJdbcTemplate jdbc;
    private final CategoryRowMapper rowMapper;

    public CategoryRepository(NamedParameterJdbcTemplate jdbc, CategoryRowMapper rowMapper) {
        this.jdbc = jdbc;
        this.rowMapper = rowMapper;
    }

    public List<Category> findAllActive() {
        return jdbc.query(
                "SELECT * FROM categories WHERE active = true ORDER BY name",
                Map.of(), rowMapper);
    }

    public Optional<Category> findById(String id) {
        return jdbc.query(
                "SELECT * FROM categories WHERE id = :id",
                Map.of("id", id), rowMapper).stream().findFirst();
    }

    public List<Category> findByParentId(String parentId) {
        return jdbc.query(
                "SELECT * FROM categories WHERE parent_id = :parentId AND active = true ORDER BY name",
                Map.of("parentId", parentId), rowMapper);
    }
}
