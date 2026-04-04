package com.shoppingcart.mapper;

import com.shoppingcart.model.User;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;

@Component
public class UserRowMapper implements RowMapper<User> {
    @Override
    public User mapRow(ResultSet rs, int rowNum) throws SQLException {
        return new User(
                rs.getObject("id", UUID.class),
                rs.getString("email"),
                rs.getString("first_name"),
                rs.getString("last_name"),
                rs.getInt("contact"),
                rs.getDate("dob").toLocalDate(),
                rs.getString("gender"),
                rs.getBoolean("active"),
                rs.getString("house"),
                rs.getString("street"),
                rs.getObject("town_id", UUID.class),
                rs.getObject("user_account_id", UUID.class),
                rs.getObject("user_type_id", UUID.class)
        );
    }
}
