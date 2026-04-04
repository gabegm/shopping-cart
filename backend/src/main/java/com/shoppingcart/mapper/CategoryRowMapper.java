package com.shoppingcart.mapper;

import com.shoppingcart.model.Category;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import java.sql.ResultSet;
import java.sql.SQLException;

@Component
public class CategoryRowMapper implements RowMapper<Category> {
    @Override
    public Category mapRow(ResultSet rs, int rowNum) throws SQLException {
        return new Category(
                rs.getString("id"),
                rs.getString("name"),
                rs.getBoolean("active"),
                rs.getString("parent_id")
        );
    }
}
