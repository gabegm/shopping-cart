package com.shoppingcart.mapper;

import com.shoppingcart.model.Menu;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import java.sql.ResultSet;
import java.sql.SQLException;

@Component
public class MenuRowMapper implements RowMapper<Menu> {
    @Override
    public Menu mapRow(ResultSet rs, int rowNum) throws SQLException {
        return new Menu(
                rs.getString("id"),
                rs.getString("name"),
                rs.getBoolean("active"),
                rs.getString("action_name"),
                rs.getString("controller_name"),
                rs.getString("parent_id")
        );
    }
}
