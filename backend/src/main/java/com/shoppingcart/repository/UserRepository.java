package com.shoppingcart.repository;

import com.shoppingcart.mapper.RoleRowMapper;
import com.shoppingcart.mapper.UserAccountRowMapper;
import com.shoppingcart.mapper.UserRowMapper;
import com.shoppingcart.model.Role;
import com.shoppingcart.model.User;
import com.shoppingcart.model.UserAccount;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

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
}
