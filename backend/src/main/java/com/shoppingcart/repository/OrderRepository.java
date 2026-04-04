package com.shoppingcart.repository;

import com.shoppingcart.dto.response.CartItemResponse;
import com.shoppingcart.dto.response.OrderItemResponse;
import com.shoppingcart.dto.response.OrderResponse;
import com.shoppingcart.mapper.OrderRowMapper;
import com.shoppingcart.model.Order;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Repository
public class OrderRepository {

    private final NamedParameterJdbcTemplate jdbc;
    private final OrderRowMapper orderRowMapper;

    public OrderRepository(NamedParameterJdbcTemplate jdbc, OrderRowMapper orderRowMapper) {
        this.jdbc = jdbc;
        this.orderRowMapper = orderRowMapper;
    }

    public List<OrderResponse> findByUserId(UUID userId) {
        String sql = """
                SELECT o.id, o.number, o.date, o.status,
                       od.id AS item_id, od.product_quantity, od.product_price,
                       od.product_vat_rate, od.product_id,
                       p.name AS product_name
                FROM orders o
                JOIN order_details od ON od.order_id = o.id
                JOIN products p ON p.id = od.product_id
                WHERE o.user_id = :userId
                ORDER BY o.date DESC, o.number DESC
                """;
        return aggregateOrders(
                jdbc.query(sql, Map.of("userId", userId), fullOrderRowMapper()));
    }

    public Optional<OrderResponse> findByIdAndUserId(UUID orderId, UUID userId) {
        String sql = """
                SELECT o.id, o.number, o.date, o.status,
                       od.id AS item_id, od.product_quantity, od.product_price,
                       od.product_vat_rate, od.product_id,
                       p.name AS product_name
                FROM orders o
                JOIN order_details od ON od.order_id = o.id
                JOIN products p ON p.id = od.product_id
                WHERE o.id = :orderId AND o.user_id = :userId
                ORDER BY p.name
                """;
        return aggregateOrders(
                jdbc.query(sql, Map.of("orderId", orderId, "userId", userId), fullOrderRowMapper()))
                .stream().findFirst();
    }

    public List<OrderResponse> findAllOrders() {
        return findAll();
    }

    public Optional<OrderResponse> findById(UUID orderId) {
        String sql = """
                SELECT o.id, o.number, o.date, o.status,
                       od.id AS item_id, od.product_quantity, od.product_price,
                       od.product_vat_rate, od.product_id,
                       p.name AS product_name
                FROM orders o
                JOIN order_details od ON od.order_id = o.id
                JOIN products p ON p.id = od.product_id
                WHERE o.id = :orderId
                ORDER BY p.name
                """;
        return aggregateOrders(
                jdbc.query(sql, Map.of("orderId", orderId), fullOrderRowMapper()))
                .stream().findFirst();
    }

    public List<OrderResponse> findAll() {
        String sql = """
                SELECT o.id, o.number, o.date, o.status,
                       od.id AS item_id, od.product_quantity, od.product_price,
                       od.product_vat_rate, od.product_id,
                       p.name AS product_name
                FROM orders o
                JOIN order_details od ON od.order_id = o.id
                JOIN products p ON p.id = od.product_id
                ORDER BY o.date DESC, o.number DESC
                """;
        return aggregateOrders(jdbc.query(sql, Map.of(), fullOrderRowMapper()));
    }

    public void updateStatus(UUID orderId, String status) {
        jdbc.update("UPDATE orders SET status = :status WHERE id = :id",
                Map.of("status", status, "id", orderId));
    }

    @Transactional
    public OrderResponse createFromCart(UUID userId, List<CartItemResponse> cartItems) {
        UUID orderId = UUID.randomUUID();

        // number is now populated by the order_number_seq DEFAULT
        jdbc.update("""
                INSERT INTO orders (id, date, status, user_id)
                VALUES (:id, :date, 'PENDING', :userId)
                """,
                new MapSqlParameterSource()
                        .addValue("id", orderId)
                        .addValue("date", LocalDate.now())
                        .addValue("userId", userId));

        for (CartItemResponse item : cartItems) {
            // Decrement stock atomically; abort if insufficient quantity remains
            int updated = jdbc.update("""
                    UPDATE products SET quantity = quantity - :qty
                    WHERE id = :productId AND quantity >= :qty
                    """,
                    new MapSqlParameterSource()
                            .addValue("qty", item.quantity())
                            .addValue("productId", item.productId()));
            if (updated == 0) {
                throw new IllegalStateException(
                        "Insufficient stock for product " + item.productId());
            }

            jdbc.update("""
                    INSERT INTO order_details
                        (id, product_quantity, product_price, product_vat_rate, order_id, product_id)
                    VALUES (:id, :qty, :price, :vatRate, :orderId, :productId)
                    """,
                    new MapSqlParameterSource()
                            .addValue("id", UUID.randomUUID())
                            .addValue("qty", item.quantity())
                            .addValue("price", item.effectiveUnitPrice())
                            .addValue("vatRate", item.vatRate())
                            .addValue("orderId", orderId)
                            .addValue("productId", item.productId()));
        }

        jdbc.update("DELETE FROM cart_items WHERE user_id = :userId", Map.of("userId", userId));

        return findByIdAndUserId(orderId, userId)
                .orElseThrow(() -> new IllegalStateException("Order not found after creation"));
    }

    // ---- private helpers ----

    private record OrderRow(UUID id, int number, LocalDate date, String status,
                            UUID productId, String productName,
                            int qty, double price, double vatRate) {}

    private org.springframework.jdbc.core.RowMapper<OrderRow> fullOrderRowMapper() {
        return (rs, rn) -> new OrderRow(
                rs.getObject("id", UUID.class),
                rs.getInt("number"),
                rs.getDate("date").toLocalDate(),
                rs.getString("status"),
                rs.getObject("product_id", UUID.class),
                rs.getString("product_name"),
                rs.getInt("product_quantity"),
                rs.getDouble("product_price"),
                rs.getDouble("product_vat_rate")
        );
    }

    private List<OrderResponse> aggregateOrders(List<OrderRow> rows) {
        var map = new java.util.LinkedHashMap<UUID, OrderResponse>();
        for (OrderRow r : rows) {
            double lineTotal = r.qty() * r.price() * (1.0 + r.vatRate() / 100.0);
            OrderItemResponse item = new OrderItemResponse(
                    r.productId(), r.productName(), r.qty(), r.price(), r.vatRate(), lineTotal);

            map.compute(r.id(), (id, existing) -> {
                if (existing == null) {
                    return new OrderResponse(id, r.number(), r.date(), r.status(),
                            new java.util.ArrayList<>(List.of(item)), lineTotal);
                } else {
                    existing.items().add(item);
                    return new OrderResponse(existing.id(), existing.number(), existing.date(),
                            existing.status(), existing.items(),
                            existing.total() + lineTotal);
                }
            });
        }
        return new java.util.ArrayList<>(map.values());
    }
}
