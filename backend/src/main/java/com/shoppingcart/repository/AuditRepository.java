package com.shoppingcart.repository;

import com.shoppingcart.mapper.AuditRowMapper;
import com.shoppingcart.model.Audit;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Repository
public class AuditRepository {
    private final NamedParameterJdbcTemplate jdbc;
    private final AuditRowMapper rowMapper;

    public AuditRepository(NamedParameterJdbcTemplate jdbc, AuditRowMapper rowMapper) {
        this.jdbc = jdbc;
        this.rowMapper = rowMapper;
    }

    public List<Audit> findAll() {
        return jdbc.query("SELECT * FROM audits ORDER BY id DESC", Map.of(), rowMapper);
    }

    public Optional<Audit> findById(UUID id) {
        return jdbc.query("SELECT * FROM audits WHERE id=:id", Map.of("id", id), rowMapper).stream().findFirst();
    }

    public UUID create(String description, String type, UUID userId) {
        UUID id = UUID.randomUUID();
        jdbc.update("""
            INSERT INTO audits (id, description, type, user_id)
            VALUES (:id, :description, :type, :userId)
            """,
            new MapSqlParameterSource()
                .addValue("id", id)
                .addValue("description", description)
                .addValue("type", type)
                .addValue("userId", userId));
        return id;
    }

    public void delete(UUID id) {
        jdbc.update("DELETE FROM audits WHERE id=:id", Map.of("id", id));
    }
}
