package com.shoppingcart.mapper;

import com.shoppingcart.model.Town;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;

@Component
public class TownRowMapper implements RowMapper<Town> {
    @Override
    public Town mapRow(ResultSet rs, int rowNum) throws SQLException {
        return new Town(
                rs.getObject("id", UUID.class),
                rs.getString("name"),
                rs.getBoolean("active"),
                rs.getObject("country_id", UUID.class)
        );
    }
}
