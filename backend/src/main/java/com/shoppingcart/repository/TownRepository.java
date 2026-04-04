package com.shoppingcart.repository;

import com.shoppingcart.dto.request.AdminTownRequest;
import com.shoppingcart.mapper.TownRowMapper;
import com.shoppingcart.model.Town;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Repository
public class TownRepository {

    private final NamedParameterJdbcTemplate jdbc;
    private final TownRowMapper rowMapper;

    public TownRepository(NamedParameterJdbcTemplate jdbc, TownRowMapper rowMapper) {
        this.jdbc = jdbc;
        this.rowMapper = rowMapper;
    }

    public List<Town> findAll() {
        return jdbc.query("SELECT * FROM towns ORDER BY name", Map.of(), rowMapper);
    }

    public Optional<Town> findById(UUID id) {
        return jdbc.query("SELECT * FROM towns WHERE id = :id", Map.of("id", id), rowMapper)
                .stream().findFirst();
    }

    public UUID create(AdminTownRequest req) {
        UUID id = UUID.randomUUID();
        jdbc.update("INSERT INTO towns (id, name, active, country_id) VALUES (:id, :name, :active, :countryId)",
                new MapSqlParameterSource().addValue("id", id).addValue("name", req.name())
                        .addValue("active", req.active()).addValue("countryId", req.countryId()));
        return id;
    }

    public void update(UUID id, AdminTownRequest req) {
        jdbc.update("UPDATE towns SET name = :name, active = :active, country_id = :countryId WHERE id = :id",
                new MapSqlParameterSource().addValue("id", id).addValue("name", req.name())
                        .addValue("active", req.active()).addValue("countryId", req.countryId()));
    }

    public void delete(UUID id) {
        jdbc.update("DELETE FROM towns WHERE id = :id", Map.of("id", id));
    }
}
