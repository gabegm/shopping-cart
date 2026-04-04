package com.shoppingcart.mapper;

import com.shoppingcart.model.UserType;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;

@Component
public class UserTypeRowMapper implements RowMapper<UserType> {
    @Override
    public UserType mapRow(ResultSet rs, int rowNum) throws SQLException {
        return new UserType(
                rs.getObject("id", UUID.class),
                rs.getString("name"),
                rs.getBoolean("active")
        );
    }
}
