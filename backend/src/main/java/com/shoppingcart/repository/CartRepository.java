package com.shoppingcart.repository;

import com.shoppingcart.dto.response.CartItemResponse;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Repository
public class CartRepository {

    private final NamedParameterJdbcTemplate jdbc;

    public CartRepository(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<CartItemResponse> findByUserId(UUID userId, UUID userTypeId) {
        String sql = loadSql("sql/cart_items.sql");
        return jdbc.query(sql, Map.of("userId", userId, "userTypeId", userTypeId), (rs, rn) -> {
            double unitPrice = rs.getDouble("unit_price");
            double saleValue = rs.getDouble("sale_value");
            double effective = rs.wasNull() ? unitPrice : unitPrice * (1.0 - saleValue / 100.0);
            double vatRate   = rs.getDouble("vat_rate");
            int    qty       = rs.getInt("quantity");
            double lineTotal = effective * qty * (1.0 + vatRate / 100.0);
            return new CartItemResponse(
                    rs.getObject("id", UUID.class),
                    qty,
                    rs.getObject("product_id", UUID.class),
                    rs.getString("product_name"),
                    rs.getString("image_url"),
                    unitPrice,
                    effective,
                    vatRate,
                    lineTotal,
                    rs.getInt("stock")
            );
        });
    }

    public void addOrUpdateItem(UUID userId, UUID productId, int quantity) {
        String sql = """
                INSERT INTO cart_items (id, quantity, product_id, user_id)
                VALUES (:id, :quantity, :productId, :userId)
                ON CONFLICT (product_id, user_id)
                DO UPDATE SET quantity = cart_items.quantity + EXCLUDED.quantity
                """;
        jdbc.update(sql, new MapSqlParameterSource()
                .addValue("id", UUID.randomUUID())
                .addValue("quantity", quantity)
                .addValue("productId", productId)
                .addValue("userId", userId));
    }

    public void updateQuantity(UUID userId, UUID productId, int quantity) {
        jdbc.update(
                "UPDATE cart_items SET quantity = :quantity WHERE user_id = :userId AND product_id = :productId",
                Map.of("quantity", quantity, "userId", userId, "productId", productId));
    }

    public void removeItem(UUID userId, UUID productId) {
        jdbc.update(
                "DELETE FROM cart_items WHERE user_id = :userId AND product_id = :productId",
                Map.of("userId", userId, "productId", productId));
    }

    public void clearCart(UUID userId) {
        jdbc.update("DELETE FROM cart_items WHERE user_id = :userId", Map.of("userId", userId));
    }

    private String loadSql(String path) {
        try {
            return new ClassPathResource(path).getContentAsString(StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to load SQL: " + path, e);
        }
    }
}
