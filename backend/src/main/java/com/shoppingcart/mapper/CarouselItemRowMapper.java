package com.shoppingcart.mapper;

import com.shoppingcart.model.CarouselItem;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;

@Component
public class CarouselItemRowMapper implements RowMapper<CarouselItem> {
    @Override
    public CarouselItem mapRow(ResultSet rs, int rowNum) throws SQLException {
        return new CarouselItem(
                rs.getObject("id", UUID.class),
                rs.getString("image_url"),
                rs.getString("description"),
                rs.getBoolean("active")
        );
    }
}
