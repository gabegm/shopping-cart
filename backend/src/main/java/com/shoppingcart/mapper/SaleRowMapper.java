package com.shoppingcart.mapper;

import com.shoppingcart.model.Sale;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;

@Component
public class SaleRowMapper implements RowMapper<Sale> {
    @Override
    public Sale mapRow(ResultSet rs, int rowNum) throws SQLException {
        return new Sale(
                rs.getObject("id", UUID.class),
                rs.getDouble("value"),
                rs.getDate("start_date").toLocalDate(),
                rs.getDate("stop_date").toLocalDate(),
                rs.getBoolean("active")
        );
    }
}
