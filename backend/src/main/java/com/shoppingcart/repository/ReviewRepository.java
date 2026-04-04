package com.shoppingcart.repository;

import com.shoppingcart.mapper.ReviewRowMapper;
import com.shoppingcart.model.Review;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Repository
public class ReviewRepository {
    private final NamedParameterJdbcTemplate jdbc;
    private final ReviewRowMapper rowMapper;

    public ReviewRepository(NamedParameterJdbcTemplate jdbc, ReviewRowMapper rowMapper) {
        this.jdbc = jdbc;
        this.rowMapper = rowMapper;
    }

    public List<Review> findAll() {
        return jdbc.query("SELECT * FROM reviews ORDER BY date DESC", Map.of(), rowMapper);
    }

    public Optional<Review> findById(UUID id) {
        return jdbc.query("SELECT * FROM reviews WHERE id=:id", Map.of("id", id), rowMapper).stream().findFirst();
    }

    public List<Review> findByProductId(UUID productId) {
        return jdbc.query("SELECT * FROM reviews WHERE product_id=:productId ORDER BY date DESC",
            Map.of("productId", productId), rowMapper);
    }

    public void updateActive(UUID id, boolean active) {
        jdbc.update("UPDATE reviews SET active=:active WHERE id=:id",
            Map.of("active", active, "id", id));
    }

    public void delete(UUID id) {
        jdbc.update("DELETE FROM reviews WHERE id=:id", Map.of("id", id));
    }
}
