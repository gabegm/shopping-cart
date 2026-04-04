package com.shoppingcart.repository;

import com.shoppingcart.dto.request.AdminUserTypeRequest;
import com.shoppingcart.mapper.UserTypeRowMapper;
import com.shoppingcart.model.UserType;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Repository
public class UserTypeRepository {

    private final NamedParameterJdbcTemplate jdbc;
    private final UserTypeRowMapper rowMapper;

    public UserTypeRepository(NamedParameterJdbcTemplate jdbc, UserTypeRowMapper rowMapper) {
        this.jdbc = jdbc;
        this.rowMapper = rowMapper;
    }

    public List<UserType> findAll() {
        return jdbc.query("SELECT * FROM user_types ORDER BY name", Map.of(), rowMapper);
    }

    public Optional<UserType> findById(UUID id) {
        return jdbc.query("SELECT * FROM user_types WHERE id = :id", Map.of("id", id), rowMapper)
                .stream().findFirst();
    }

    public UUID create(AdminUserTypeRequest req) {
        UUID id = UUID.randomUUID();
        jdbc.update("INSERT INTO user_types (id, name, active) VALUES (:id, :name, :active)",
                new MapSqlParameterSource().addValue("id", id).addValue("name", req.name()).addValue("active", req.active()));
        return id;
    }

    public void update(UUID id, AdminUserTypeRequest req) {
        jdbc.update("UPDATE user_types SET name = :name, active = :active WHERE id = :id",
                new MapSqlParameterSource().addValue("id", id).addValue("name", req.name()).addValue("active", req.active()));
    }

    public void delete(UUID id) {
        jdbc.update("DELETE FROM user_types WHERE id = :id", Map.of("id", id));
    }
}
