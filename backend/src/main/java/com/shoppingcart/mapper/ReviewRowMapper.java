package com.shoppingcart.mapper;

import com.shoppingcart.model.Review;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;

@Component
public class ReviewRowMapper implements RowMapper<Review> {
    @Override
    public Review mapRow(ResultSet rs, int rowNum) throws SQLException {
        return new Review(
                rs.getObject("id", UUID.class),
                rs.getString("description"),
                rs.getInt("rating"),
                rs.getDate("date").toLocalDate(),
                rs.getBoolean("active"),
                rs.getObject("user_id", UUID.class),
                rs.getObject("product_id", UUID.class)
        );
    }
}
