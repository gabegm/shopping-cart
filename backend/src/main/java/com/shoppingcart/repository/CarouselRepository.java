package com.shoppingcart.repository;

import com.shoppingcart.dto.request.AdminCarouselRequest;
import com.shoppingcart.mapper.CarouselItemRowMapper;
import com.shoppingcart.model.CarouselItem;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Repository
public class CarouselRepository {

    private final NamedParameterJdbcTemplate jdbc;
    private final CarouselItemRowMapper rowMapper;

    public CarouselRepository(NamedParameterJdbcTemplate jdbc, CarouselItemRowMapper rowMapper) {
        this.jdbc = jdbc;
        this.rowMapper = rowMapper;
    }

    public List<CarouselItem> findAll() {
        return jdbc.query("SELECT * FROM carousel_items ORDER BY description", Map.of(), rowMapper);
    }

    public List<CarouselItem> findActive() {
        return jdbc.query("SELECT * FROM carousel_items WHERE active = true ORDER BY description", Map.of(), rowMapper);
    }

    public Optional<CarouselItem> findById(UUID id) {
        return jdbc.query("SELECT * FROM carousel_items WHERE id = :id", Map.of("id", id), rowMapper)
                .stream().findFirst();
    }

    public UUID create(AdminCarouselRequest req) {
        UUID id = UUID.randomUUID();
        jdbc.update("INSERT INTO carousel_items (id, image_url, description, active) VALUES (:id, :img, :desc, :active)",
                new MapSqlParameterSource().addValue("id", id).addValue("img", req.imageUrl())
                        .addValue("desc", req.description()).addValue("active", req.active()));
        return id;
    }

    public void update(UUID id, AdminCarouselRequest req) {
        jdbc.update("UPDATE carousel_items SET image_url = :img, description = :desc, active = :active WHERE id = :id",
                new MapSqlParameterSource().addValue("id", id).addValue("img", req.imageUrl())
                        .addValue("desc", req.description()).addValue("active", req.active()));
    }

    public void delete(UUID id) {
        jdbc.update("DELETE FROM carousel_items WHERE id = :id", Map.of("id", id));
    }
}
