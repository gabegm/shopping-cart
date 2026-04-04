package com.shoppingcart.repository;

import com.shoppingcart.dto.request.AdminMenuRequest;
import com.shoppingcart.mapper.MenuRowMapper;
import com.shoppingcart.model.Menu;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class MenuRepository {

    private final NamedParameterJdbcTemplate jdbc;
    private final MenuRowMapper rowMapper;

    public MenuRepository(NamedParameterJdbcTemplate jdbc, MenuRowMapper rowMapper) {
        this.jdbc = jdbc;
        this.rowMapper = rowMapper;
    }

    public List<Menu> findAll() {
        return jdbc.query("SELECT * FROM menus ORDER BY name", Map.of(), rowMapper);
    }

    public List<Menu> findAllActive() {
        return jdbc.query("SELECT * FROM menus WHERE active = true ORDER BY name", Map.of(), rowMapper);
    }

    public Optional<Menu> findById(String id) {
        return jdbc.query("SELECT * FROM menus WHERE id = :id", Map.of("id", id), rowMapper)
                .stream().findFirst();
    }

    public void create(AdminMenuRequest req) {
        jdbc.update("""
                INSERT INTO menus (id, name, active, action_name, controller_name, parent_id)
                VALUES (:id, :name, :active, :action, :controller, :parentId)
                """,
                new MapSqlParameterSource().addValue("id", req.id()).addValue("name", req.name())
                        .addValue("active", req.active()).addValue("action", req.actionName())
                        .addValue("controller", req.controllerName()).addValue("parentId", req.parentId()));
    }

    public void update(String id, AdminMenuRequest req) {
        jdbc.update("""
                UPDATE menus SET name = :name, active = :active,
                                 action_name = :action, controller_name = :controller, parent_id = :parentId
                WHERE id = :id
                """,
                new MapSqlParameterSource().addValue("id", id).addValue("name", req.name())
                        .addValue("active", req.active()).addValue("action", req.actionName())
                        .addValue("controller", req.controllerName()).addValue("parentId", req.parentId()));
    }

    public void delete(String id) {
        jdbc.update("DELETE FROM menus WHERE id = :id", Map.of("id", id));
    }
}
