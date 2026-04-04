package com.shoppingcart.repository;

import com.shoppingcart.mapper.CategoryRowMapper;
import com.shoppingcart.model.Category;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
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

    public List<Category> findAll() {
        return jdbc.query("SELECT * FROM categories ORDER BY name", Map.of(), rowMapper);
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

    public void create(com.shoppingcart.dto.request.AdminCategoryRequest req) {
        jdbc.update("INSERT INTO categories (id, name, active, parent_id) VALUES (:id, :name, :active, :parentId)",
                new MapSqlParameterSource().addValue("id", req.id()).addValue("name", req.name())
                        .addValue("active", req.active()).addValue("parentId", req.parentId()));
    }

    public void update(String id, com.shoppingcart.dto.request.AdminCategoryRequest req) {
        jdbc.update("UPDATE categories SET name = :name, active = :active, parent_id = :parentId WHERE id = :id",
                new MapSqlParameterSource().addValue("id", id).addValue("name", req.name())
                        .addValue("active", req.active()).addValue("parentId", req.parentId()));
    }

    public void delete(String id) {
        jdbc.update("DELETE FROM categories WHERE id = :id", Map.of("id", id));
    }

    public List<Category> findByParentId(String parentId) {
        return jdbc.query(
                "SELECT * FROM categories WHERE parent_id = :parentId AND active = true ORDER BY name",
                Map.of("parentId", parentId), rowMapper);
    }
}
