package com.shoppingcart.repository;

import com.shoppingcart.dto.request.AdminCountryRequest;
import com.shoppingcart.mapper.CountryRowMapper;
import com.shoppingcart.model.Country;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Repository
public class CountryRepository {

    private final NamedParameterJdbcTemplate jdbc;
    private final CountryRowMapper rowMapper;

    public CountryRepository(NamedParameterJdbcTemplate jdbc, CountryRowMapper rowMapper) {
        this.jdbc = jdbc;
        this.rowMapper = rowMapper;
    }

    public List<Country> findAll() {
        return jdbc.query("SELECT * FROM countries ORDER BY name", Map.of(), rowMapper);
    }

    public Optional<Country> findById(UUID id) {
        return jdbc.query("SELECT * FROM countries WHERE id = :id", Map.of("id", id), rowMapper)
                .stream().findFirst();
    }

    public UUID create(AdminCountryRequest req) {
        UUID id = UUID.randomUUID();
        jdbc.update("INSERT INTO countries (id, name, active) VALUES (:id, :name, :active)",
                new MapSqlParameterSource().addValue("id", id).addValue("name", req.name()).addValue("active", req.active()));
        return id;
    }

    public void update(UUID id, AdminCountryRequest req) {
        jdbc.update("UPDATE countries SET name = :name, active = :active WHERE id = :id",
                new MapSqlParameterSource().addValue("id", id).addValue("name", req.name()).addValue("active", req.active()));
    }

    public void delete(UUID id) {
        jdbc.update("DELETE FROM countries WHERE id = :id", Map.of("id", id));
    }
}
