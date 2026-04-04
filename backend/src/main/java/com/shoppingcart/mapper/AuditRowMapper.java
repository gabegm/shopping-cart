package com.shoppingcart.mapper;

import com.shoppingcart.model.Audit;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;

@Component
public class AuditRowMapper implements RowMapper<Audit> {
    @Override
    public Audit mapRow(ResultSet rs, int rowNum) throws SQLException {
        return new Audit(
                rs.getObject("id", UUID.class),
                rs.getString("description"),
                rs.getString("type"),
                rs.getObject("user_id", UUID.class)
        );
    }
}
