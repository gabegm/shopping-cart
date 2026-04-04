package com.shoppingcart.repository;

import com.shoppingcart.dto.request.AdminRoleRequest;
import com.shoppingcart.mapper.RoleRowMapper;
import com.shoppingcart.model.Role;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Repository
public class RoleRepository {

    private final NamedParameterJdbcTemplate jdbc;
    private final RoleRowMapper rowMapper;

    public RoleRepository(NamedParameterJdbcTemplate jdbc, RoleRowMapper rowMapper) {
        this.jdbc = jdbc;
        this.rowMapper = rowMapper;
    }

    public List<Role> findAll() {
        return jdbc.query("SELECT * FROM roles ORDER BY name", Map.of(), rowMapper);
    }

    public Optional<Role> findById(UUID id) {
        return jdbc.query("SELECT * FROM roles WHERE id = :id", Map.of("id", id), rowMapper)
                .stream().findFirst();
    }

    public UUID create(AdminRoleRequest req) {
        UUID id = UUID.randomUUID();
        jdbc.update("INSERT INTO roles (id, code, name, active) VALUES (:id, :code, :name, :active)",
                new MapSqlParameterSource().addValue("id", id).addValue("code", req.code())
                        .addValue("name", req.name()).addValue("active", req.active()));
        return id;
    }

    public void update(UUID id, AdminRoleRequest req) {
        jdbc.update("UPDATE roles SET code = :code, name = :name, active = :active WHERE id = :id",
                new MapSqlParameterSource().addValue("id", id).addValue("code", req.code())
                        .addValue("name", req.name()).addValue("active", req.active()));
    }

    public void delete(UUID id) {
        jdbc.update("DELETE FROM roles WHERE id = :id", Map.of("id", id));
    }
}
