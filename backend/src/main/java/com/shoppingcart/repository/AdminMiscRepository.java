package com.shoppingcart.repository;

import com.shoppingcart.mapper.AuditRowMapper;
import com.shoppingcart.mapper.ReviewRowMapper;
import com.shoppingcart.model.Audit;
import com.shoppingcart.model.Review;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Repository
public class AdminMiscRepository {

    private final NamedParameterJdbcTemplate jdbc;
    private final ReviewRowMapper reviewRowMapper;
    private final AuditRowMapper auditRowMapper;

    public AdminMiscRepository(NamedParameterJdbcTemplate jdbc, ReviewRowMapper reviewRowMapper, AuditRowMapper auditRowMapper) {
        this.jdbc = jdbc;
        this.reviewRowMapper = reviewRowMapper;
        this.auditRowMapper = auditRowMapper;
    }

    // ---- Reviews ----
    public List<Review> findAllReviews() {
        return jdbc.query("SELECT * FROM reviews ORDER BY date DESC", Map.of(), reviewRowMapper);
    }

    public void setReviewActive(UUID id, boolean active) {
        jdbc.update("UPDATE reviews SET active = :active WHERE id = :id",
                Map.of("active", active, "id", id));
    }

    public void deleteReview(UUID id) {
        jdbc.update("DELETE FROM reviews WHERE id = :id", Map.of("id", id));
    }

    // ---- Audits ----
    public List<Audit> findAllAudits() {
        return jdbc.query("SELECT * FROM audits ORDER BY id", Map.of(), auditRowMapper);
    }

    public void createAudit(UUID userId, String description, String type) {
        jdbc.update("INSERT INTO audits (id, description, type, user_id) VALUES (:id, :desc, :type, :userId)",
                new MapSqlParameterSource().addValue("id", UUID.randomUUID())
                        .addValue("desc", description).addValue("type", type).addValue("userId", userId));
    }
}
