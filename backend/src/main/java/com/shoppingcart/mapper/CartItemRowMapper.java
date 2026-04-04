package com.shoppingcart.mapper;

import com.shoppingcart.model.CartItem;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;

@Component
public class CartItemRowMapper implements RowMapper<CartItem> {
    @Override
    public CartItem mapRow(ResultSet rs, int rowNum) throws SQLException {
        return new CartItem(
                rs.getObject("id", UUID.class),
                rs.getInt("quantity"),
                rs.getObject("product_id", UUID.class),
                rs.getObject("user_id", UUID.class)
        );
    }
}
