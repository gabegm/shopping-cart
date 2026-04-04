package com.shoppingcart.mapper;

import com.shoppingcart.model.ProductPrice;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;

@Component
public class ProductPriceRowMapper implements RowMapper<ProductPrice> {
    @Override
    public ProductPrice mapRow(ResultSet rs, int rowNum) throws SQLException {
        return new ProductPrice(
                rs.getObject("product_id", UUID.class),
                rs.getObject("user_type_id", UUID.class),
                rs.getDouble("price")
        );
    }
}
