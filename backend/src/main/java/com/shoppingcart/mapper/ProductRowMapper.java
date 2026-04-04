package com.shoppingcart.mapper;

import com.shoppingcart.model.Product;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;

@Component
public class ProductRowMapper implements RowMapper<Product> {
    @Override
    public Product mapRow(ResultSet rs, int rowNum) throws SQLException {
        String saleIdStr = rs.getString("sale_id");
        return new Product(
                rs.getObject("id", UUID.class),
                rs.getString("name"),
                rs.getString("description"),
                rs.getString("image_url"),
                rs.getDouble("vat_rate"),
                rs.getInt("quantity"),
                rs.getBoolean("active"),
                rs.getString("category_id"),
                saleIdStr != null ? UUID.fromString(saleIdStr) : null
        );
    }
}
