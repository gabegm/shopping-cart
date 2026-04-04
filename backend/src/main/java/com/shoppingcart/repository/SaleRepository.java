package com.shoppingcart.repository;

import com.shoppingcart.dto.request.AdminSaleRequest;
import com.shoppingcart.mapper.SaleRowMapper;
import com.shoppingcart.model.Sale;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Repository
public class SaleRepository {

    private final NamedParameterJdbcTemplate jdbc;
    private final SaleRowMapper rowMapper;

    public SaleRepository(NamedParameterJdbcTemplate jdbc, SaleRowMapper rowMapper) {
        this.jdbc = jdbc;
        this.rowMapper = rowMapper;
    }

    public List<Sale> findAll() {
        return jdbc.query("SELECT * FROM sales ORDER BY start_date DESC", Map.of(), rowMapper);
    }

    public Optional<Sale> findById(UUID id) {
        return jdbc.query("SELECT * FROM sales WHERE id = :id", Map.of("id", id), rowMapper)
                .stream().findFirst();
    }

    public UUID create(AdminSaleRequest req) {
        UUID id = UUID.randomUUID();
        jdbc.update("""
                INSERT INTO sales (id, value, start_date, stop_date, active)
                VALUES (:id, :value, :start, :stop, :active)
                """,
                new MapSqlParameterSource()
                        .addValue("id", id).addValue("value", req.value())
                        .addValue("start", req.startDate()).addValue("stop", req.stopDate())
                        .addValue("active", req.active()));
        return id;
    }

    public void update(UUID id, AdminSaleRequest req) {
        jdbc.update("""
                UPDATE sales SET value = :value, start_date = :start,
                                 stop_date = :stop, active = :active
                WHERE id = :id
                """,
                new MapSqlParameterSource()
                        .addValue("id", id).addValue("value", req.value())
                        .addValue("start", req.startDate()).addValue("stop", req.stopDate())
                        .addValue("active", req.active()));
    }

    public void delete(UUID id) {
        jdbc.update("DELETE FROM sales WHERE id = :id", Map.of("id", id));
    }
}
