package com.shoppingcart.mapper;

import com.shoppingcart.model.OrderDetail;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;

@Component
public class OrderDetailRowMapper implements RowMapper<OrderDetail> {
    @Override
    public OrderDetail mapRow(ResultSet rs, int rowNum) throws SQLException {
        return new OrderDetail(
                rs.getObject("id", UUID.class),
                rs.getInt("product_quantity"),
                rs.getDouble("product_price"),
                rs.getDouble("product_vat_rate"),
                rs.getObject("order_id", UUID.class),
                rs.getObject("product_id", UUID.class)
        );
    }
}
