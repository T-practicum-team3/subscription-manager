package ru.tpracticum.subscriptionmanager.auth.repository;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import ru.tpracticum.subscriptionmanager.auth.model.User;

import java.util.Locale;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class UserRepository {

    private final JdbcTemplate jdbc;
    private final UserRowMapper mapper;

    public User create(String email, String passwordHash) {

        String sql = """
                INSERT INTO users (email, password_hash)
                VALUES (?, ?)
                RETURNING *
                """;

        return jdbc.queryForObject(
                sql,
                mapper,
                normalizeEmail(email),
                passwordHash
        );
    }

    public Optional<User> findById(long id) {

        String sql = """
                SELECT *
                FROM users
                WHERE id = ?
                """;

        return jdbc.query(sql, mapper, id)
                .stream()
                .findFirst();
    }

    public Optional<User> findByEmail(String email) {

        String sql = """
                SELECT *
                FROM users
                WHERE email = ?
                """;

        return jdbc.query(sql, mapper, normalizeEmail(email))
                .stream()
                .findFirst();
    }

    public boolean existsByEmail(String email) {

        String sql = """
                SELECT EXISTS (
                    SELECT 1
                    FROM users
                    WHERE email = ?
                )
                """;

        return Boolean.TRUE.equals(
                jdbc.queryForObject(
                        sql,
                        Boolean.class,
                        normalizeEmail(email)
                )
        );
    }

    private static String normalizeEmail(String email) {
        return email.strip().toLowerCase(Locale.ROOT);
    }
}