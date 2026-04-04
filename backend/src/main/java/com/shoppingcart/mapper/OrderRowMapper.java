package com.shoppingcart.mapper;

import com.shoppingcart.model.Order;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;

@Component
public class OrderRowMapper implements RowMapper<Order> {
    @Override
    public Order mapRow(ResultSet rs, int rowNum) throws SQLException {
        return new Order(
                rs.getObject("id", UUID.class),
                rs.getDate("date").toLocalDate(),
                rs.getString("status"),
                rs.getInt("number"),
                rs.getObject("user_id", UUID.class)
        );
    }
}
