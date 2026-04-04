package com.shoppingcart.repository;

import com.shoppingcart.dto.response.UserProfileResponse;
import com.shoppingcart.mapper.RoleRowMapper;
import com.shoppingcart.mapper.UserAccountRowMapper;
import com.shoppingcart.mapper.UserRowMapper;
import com.shoppingcart.model.Role;
import com.shoppingcart.model.User;
import com.shoppingcart.model.UserAccount;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Repository
public class UserRepository {

    private final NamedParameterJdbcTemplate jdbc;
    private final UserRowMapper userRowMapper;
    private final UserAccountRowMapper accountRowMapper;
    private final RoleRowMapper roleRowMapper;

    public UserRepository(NamedParameterJdbcTemplate jdbc,
                          UserRowMapper userRowMapper,
                          UserAccountRowMapper accountRowMapper,
                          RoleRowMapper roleRowMapper) {
        this.jdbc = jdbc;
        this.userRowMapper = userRowMapper;
        this.accountRowMapper = accountRowMapper;
        this.roleRowMapper = roleRowMapper;
    }

    public Optional<UserAccount> findAccountByUsername(String username) {
        String sql = "SELECT * FROM user_accounts WHERE username = :username";
        return jdbc.query(sql, Map.of("username", username), accountRowMapper)
                .stream().findFirst();
    }

    public List<Role> findRolesByAccountId(UUID accountId) {
        String sql = """
                SELECT r.* FROM roles r
                JOIN user_account_roles uar ON uar.role_id = r.id
                WHERE uar.user_account_id = :accountId
                """;
        return jdbc.query(sql, Map.of("accountId", accountId), roleRowMapper);
    }

    public Optional<User> findByAccountId(UUID accountId) {
        String sql = "SELECT * FROM users WHERE user_account_id = :accountId";
        return jdbc.query(sql, Map.of("accountId", accountId), userRowMapper)
                .stream().findFirst();
    }

    public boolean existsByUsername(String username) {
        String sql = "SELECT COUNT(*) FROM user_accounts WHERE username = :username";
        Integer count = jdbc.queryForObject(sql, Map.of("username", username), Integer.class);
        return count != null && count > 0;
    }

    public Optional<UUID> findIdByUsername(String username) {
        String sql = """
                SELECT u.id FROM users u
                JOIN user_accounts ua ON ua.id = u.user_account_id
                WHERE ua.username = :username
                """;
        return jdbc.query(sql, Map.of("username", username),
                (rs, rn) -> rs.getObject("id", UUID.class))
                .stream().findFirst();
    }

    public boolean existsByEmail(String email) {
        String sql = "SELECT COUNT(*) FROM users WHERE email = :email";
        Integer count = jdbc.queryForObject(sql, Map.of("email", email), Integer.class);
        return count != null && count > 0;
    }

    public UUID createAccount(String username, String hashedPassword) {
        UUID id = UUID.randomUUID();
        String sql = """
                INSERT INTO user_accounts (id, username, password, active)
                VALUES (:id, :username, :password, true)
                """;
        jdbc.update(sql, new MapSqlParameterSource()
                .addValue("id", id)
                .addValue("username", username)
                .addValue("password", hashedPassword));
        return id;
    }

    public UUID createUser(UUID accountId, UUID defaultUserTypeId,
                           String email, String firstName, String lastName,
                           int contact, java.time.LocalDate dob, String gender,
                           String house, String street, UUID townId) {
        UUID id = UUID.randomUUID();
        String sql = """
                INSERT INTO users
                    (id, email, first_name, last_name, contact, dob, gender,
                     active, house, street, town_id, user_account_id, user_type_id)
                VALUES
                    (:id, :email, :firstName, :lastName, :contact, :dob, :gender,
                     true, :house, :street, :townId, :accountId, :userTypeId)
                """;
        jdbc.update(sql, new MapSqlParameterSource()
                .addValue("id", id)
                .addValue("email", email)
                .addValue("firstName", firstName)
                .addValue("lastName", lastName)
                .addValue("contact", contact)
                .addValue("dob", dob)
                .addValue("gender", gender)
                .addValue("house", house)
                .addValue("street", street)
                .addValue("townId", townId)
                .addValue("accountId", accountId)
                .addValue("userTypeId", defaultUserTypeId));
        return id;
    }

    public void assignRole(UUID accountId, UUID roleId) {
        String sql = """
                INSERT INTO user_account_roles (user_account_id, role_id)
                VALUES (:accountId, :roleId)
                ON CONFLICT DO NOTHING
                """;
        jdbc.update(sql, Map.of("accountId", accountId, "roleId", roleId));
    }

    public Optional<UUID> findDefaultUserTypeId() {
        String sql = "SELECT id FROM user_types WHERE active = true ORDER BY name LIMIT 1";
        return jdbc.query(sql, Map.of(), (rs, rn) -> rs.getObject("id", UUID.class))
                .stream().findFirst();
    }

    public Optional<UUID> findDefaultRoleId() {
        String sql = "SELECT id FROM roles WHERE code = 'USR' AND active = true LIMIT 1";
        return jdbc.query(sql, Map.of(), (rs, rn) -> rs.getObject("id", UUID.class))
                .stream().findFirst();
    }

    public Optional<UserProfileResponse> findProfileByUserId(UUID userId) {
        String sql = """
                SELECT ua.username, u.id, u.email, u.first_name, u.last_name,
                       u.contact, u.dob, u.gender, u.house, u.street,
                       u.town_id, t.name AS town_name,
                       u.user_type_id, ut.name AS user_type_name
                FROM users u
                JOIN user_accounts ua ON ua.id = u.user_account_id
                JOIN towns t ON t.id = u.town_id
                JOIN user_types ut ON ut.id = u.user_type_id
                WHERE u.id = :userId
                """;
        return jdbc.query(sql, Map.of("userId", userId), (rs, rn) -> new UserProfileResponse(
                rs.getObject("id", UUID.class),
                rs.getString("username"),
                rs.getString("email"),
                rs.getString("first_name"),
                rs.getString("last_name"),
                rs.getInt("contact"),
                rs.getDate("dob").toLocalDate(),
                rs.getString("gender"),
                rs.getString("house"),
                rs.getString("street"),
                rs.getObject("town_id", UUID.class),
                rs.getString("town_name"),
                rs.getObject("user_type_id", UUID.class),
                rs.getString("user_type_name")
        )).stream().findFirst();
    }

    public Optional<UserProfileResponse> findProfileByAccountId(UUID accountId) {
        String sql = """
                SELECT ua.username, u.id, u.email, u.first_name, u.last_name,
                       u.contact, u.dob, u.gender, u.house, u.street,
                       u.town_id, t.name AS town_name,
                       u.user_type_id, ut.name AS user_type_name
                FROM user_accounts ua
                JOIN users u ON u.user_account_id = ua.id
                JOIN towns t ON t.id = u.town_id
                JOIN user_types ut ON ut.id = u.user_type_id
                WHERE ua.id = :accountId
                """;
        return jdbc.query(sql, Map.of("accountId", accountId), (rs, rn) -> new UserProfileResponse(
                rs.getObject("id", UUID.class),
                rs.getString("username"),
                rs.getString("email"),
                rs.getString("first_name"),
                rs.getString("last_name"),
                rs.getInt("contact"),
                rs.getDate("dob").toLocalDate(),
                rs.getString("gender"),
                rs.getString("house"),
                rs.getString("street"),
                rs.getObject("town_id", UUID.class),
                rs.getString("town_name"),
                rs.getObject("user_type_id", UUID.class),
                rs.getString("user_type_name")
        )).stream().findFirst();
    }

    public void updateProfile(UUID userId, String email, String firstName, String lastName,
                              java.time.LocalDate dob, String gender, int contact,
                              String house, String street, UUID townId) {
        jdbc.update("""
                UPDATE users SET email = :email, first_name = :firstName, last_name = :lastName,
                                 dob = :dob, gender = :gender,
                                 contact = :contact, house = :house, street = :street,
                                 town_id = :townId
                WHERE id = :userId
                """,
                new MapSqlParameterSource()
                        .addValue("email", email)
                        .addValue("firstName", firstName)
                        .addValue("lastName", lastName)
                        .addValue("dob", dob)
                        .addValue("gender", gender)
                        .addValue("contact", contact)
                        .addValue("house", house)
                        .addValue("street", street)
                        .addValue("townId", townId)
                        .addValue("userId", userId));
    }

    public List<com.shoppingcart.dto.response.AdminUserResponse> findAllUsersForAdmin() {
        return findAllForAdmin();
    }

    public void updateUserAdmin(UUID userId, com.shoppingcart.dto.request.AdminUserRequest req) {
        updateUserAdmin(userId, req.active(), UUID.fromString(req.userTypeId()));
    }

    public List<com.shoppingcart.dto.response.AdminUserResponse> findAllForAdmin() {
        String sql = """
                SELECT ua.id AS account_id, ua.username, ua.active,
                       u.id AS user_id, u.email, u.first_name, u.last_name,
                       ut.name AS user_type_name,
                       STRING_AGG(r.code, ',') AS role_codes
                FROM user_accounts ua
                JOIN users u ON u.user_account_id = ua.id
                JOIN user_types ut ON ut.id = u.user_type_id
                LEFT JOIN user_account_roles uar ON uar.user_account_id = ua.id
                LEFT JOIN roles r ON r.id = uar.role_id
                GROUP BY ua.id, ua.username, ua.active, u.id, u.email, u.first_name, u.last_name, ut.name
                ORDER BY ua.username
                """;
        return jdbc.query(sql, Map.of(), (rs, rn) -> {
            String roles = rs.getString("role_codes");
            return new com.shoppingcart.dto.response.AdminUserResponse(
                    rs.getObject("user_id", UUID.class),
                    rs.getString("username"),
                    rs.getString("email"),
                    rs.getString("first_name"),
                    rs.getString("last_name"),
                    rs.getBoolean("active"),
                    rs.getString("user_type_name"),
                    roles != null ? java.util.Arrays.asList(roles.split(",")) : java.util.List.of()
            );
        });
    }

    @Transactional
    public void updateUserAdmin(UUID userId, boolean active, UUID userTypeId) {
        jdbc.update("UPDATE users SET user_type_id = :userTypeId WHERE id = :userId",
                new MapSqlParameterSource()
                        .addValue("userId", userId)
                        .addValue("userTypeId", userTypeId));
        jdbc.update("""
                UPDATE user_accounts SET active = :active
                  WHERE id = (SELECT user_account_id FROM users WHERE id = :userId)
                """,
                new MapSqlParameterSource()
                        .addValue("userId", userId)
                        .addValue("active", active));
    }
}
