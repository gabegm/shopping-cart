package com.shoppingcart.repository;

import com.shoppingcart.dto.response.ProductResponse;
import com.shoppingcart.dto.response.ReviewResponse;
import com.shoppingcart.mapper.ProductRowMapper;
import com.shoppingcart.model.Product;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.*;

@Repository
public class ProductRepository {

    private final NamedParameterJdbcTemplate jdbc;
    private final ProductRowMapper rowMapper;

    public ProductRepository(NamedParameterJdbcTemplate jdbc, ProductRowMapper rowMapper) {
        this.jdbc = jdbc;
        this.rowMapper = rowMapper;
    }

    public List<ProductResponse> findAllActive(UUID userTypeId) {
        String sql = loadSql("sql/products_list.sql");
        return jdbc.query(sql, Map.of("userTypeId", userTypeId), productResponseMapper());
    }

    public List<ProductResponse> findByCategory(String categoryId, UUID userTypeId) {
        String sql = loadSql("sql/products_by_category.sql");
        return jdbc.query(sql, Map.of("categoryId", categoryId, "userTypeId", userTypeId), productResponseMapper());
    }

    public List<ProductResponse> search(String query, UUID userTypeId) {
        String sql = loadSql("sql/products_search.sql");
        return jdbc.query(sql, Map.of("query", query, "userTypeId", userTypeId), productResponseMapper());
    }

    public Optional<Product> findById(UUID id) {
        return jdbc.query(
                "SELECT * FROM products WHERE id = :id",
                Map.of("id", id), rowMapper).stream().findFirst();
    }

    public Optional<ProductResponse> findByIdAsResponse(UUID id, UUID userTypeId) {
        String sql = loadSql("sql/products_list.sql")
                .replace("WHERE p.active = true", "WHERE p.active = true AND p.id = :id");
        return jdbc.query(sql,
                Map.of("id", id, "userTypeId", userTypeId),
                productResponseMapper()).stream().findFirst();
    }

    public List<ReviewResponse> findReviewsByProductId(UUID productId) {
        String sql = """
                SELECT r.id, r.description, r.rating, r.date, ua.username
                FROM reviews r
                JOIN users u ON u.id = r.user_id
                JOIN user_accounts ua ON ua.id = u.user_account_id
                WHERE r.product_id = :productId AND r.active = true
                ORDER BY r.date DESC
                """;
        return jdbc.query(sql, Map.of("productId", productId), (rs, rn) -> new ReviewResponse(
                rs.getObject("id", UUID.class),
                rs.getString("description"),
                rs.getInt("rating"),
                rs.getDate("date").toLocalDate(),
                rs.getString("username")
        ));
    }

    public List<Product> findAll() {
        return jdbc.query("SELECT * FROM products ORDER BY name", Map.of(), rowMapper);
    }

    public UUID create(com.shoppingcart.dto.request.AdminProductRequest req) {
        UUID id = UUID.randomUUID();
        String sql = """
                INSERT INTO products (id, name, description, image_url, vat_rate, quantity, active, category_id, sale_id)
                VALUES (:id, :name, :desc, :img, :vat, :qty, :active, :catId, :saleId)
                """;
        jdbc.update(sql, new MapSqlParameterSource()
                .addValue("id", id).addValue("name", req.name()).addValue("desc", req.description())
                .addValue("img", req.imageUrl()).addValue("vat", req.vatRate()).addValue("qty", req.quantity())
                .addValue("active", req.active()).addValue("catId", req.categoryId())
                .addValue("saleId", req.saleId() != null ? UUID.fromString(req.saleId()) : null));
        return id;
    }

    public void update(UUID id, com.shoppingcart.dto.request.AdminProductRequest req) {
        String sql = """
                UPDATE products SET name = :name, description = :desc, image_url = :img,
                    vat_rate = :vat, quantity = :qty, active = :active,
                    category_id = :catId, sale_id = :saleId
                WHERE id = :id
                """;
        jdbc.update(sql, new MapSqlParameterSource()
                .addValue("id", id).addValue("name", req.name()).addValue("desc", req.description())
                .addValue("img", req.imageUrl()).addValue("vat", req.vatRate()).addValue("qty", req.quantity())
                .addValue("active", req.active()).addValue("catId", req.categoryId())
                .addValue("saleId", req.saleId() != null ? UUID.fromString(req.saleId()) : null));
    }

        public void delete(UUID id) {
        jdbc.update("DELETE FROM products WHERE id = :id", Map.of("id", id));
    }

    public void addReview(UUID productId, UUID userId, String description, int rating) {
        String sql = """
                INSERT INTO reviews (id, description, rating, date, active, user_id, product_id)
                VALUES (:id, :description, :rating, :date, true, :userId, :productId)
                """;
        jdbc.update(sql, new MapSqlParameterSource()
                .addValue("id", UUID.randomUUID())
                .addValue("description", description)
                .addValue("rating", rating)
                .addValue("date", LocalDate.now())
                .addValue("userId", userId)
                .addValue("productId", productId));
    }

    // RowMapper inline — avoids a separate class for the rich projection
    private org.springframework.jdbc.core.RowMapper<ProductResponse> productResponseMapper() {
        return (rs, rn) -> {
            String saleIdStr = rs.getString("sale_id");
            String saleDateStart = rs.getString("sale_start");
            String saleDateStop  = rs.getString("sale_stop");
            double price     = rs.getDouble("price");
            Double saleValue = rs.wasNull() ? null : rs.getDouble("sale_value");
            double effective = (saleValue != null) ? price * (1.0 - saleValue / 100.0) : price;
            return new ProductResponse(
                    rs.getObject("id", UUID.class),
                    rs.getString("name"),
                    rs.getString("description"),
                    rs.getString("image_url"),
                    rs.getDouble("vat_rate"),
                    rs.getInt("quantity"),
                    rs.getString("category_id"),
                    rs.getString("category_name"),
                    saleIdStr != null ? UUID.fromString(saleIdStr) : null,
                    saleValue,
                    saleDateStart != null ? LocalDate.parse(saleDateStart) : null,
                    saleDateStop  != null ? LocalDate.parse(saleDateStop)  : null,
                    price,
                    effective,
                    rs.getDouble("avg_rating"),
                    rs.getLong("review_count")
            );
        };
    }

    private String loadSql(String path) {
        try {
            return new ClassPathResource(path)
                    .getContentAsString(StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to load SQL: " + path, e);
        }
    }
}
