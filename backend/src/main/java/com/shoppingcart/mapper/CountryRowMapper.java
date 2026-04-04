package com.shoppingcart.mapper;

import com.shoppingcart.model.Country;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;

@Component
public class CountryRowMapper implements RowMapper<Country> {
    @Override
    public Country mapRow(ResultSet rs, int rowNum) throws SQLException {
        return new Country(
                rs.getObject("id", UUID.class),
                rs.getString("name"),
                rs.getBoolean("active")
        );
    }
}
