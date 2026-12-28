package ru.tpracticum.subscriptionmanager;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@Transactional
class DatabaseSchemaTests {

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void catalogServiceIsActiveByDefault() {
        Boolean isActive = jdbc.queryForObject("""
            INSERT INTO catalog_services (name, category, default_amount)
            VALUES ('Test Service', 'Music', 299.00)
            RETURNING is_active
            """, Boolean.class);

        assertThat(isActive).isTrue();
    }

    @Test
    void rejectsNegativeAmount() {
        long userId = createUser();
        assertThatThrownBy(() -> createSubscription(userId, -1))
                .isInstanceOf(DataIntegrityViolationException.class)
                .hasRootCauseInstanceOf(java.sql.SQLException.class);
    }

    @Test
    void reminderIsUniqueForSubscriptionDateAndChannel() {
        long id = createSubscription(createUser(), 299);
        String sql = """
                INSERT INTO notification_log (subscription_id, charge_date, channel)
                VALUES (?, CURRENT_DATE + ?, ?)
                """;
        jdbc.update(sql, id, 0, "EMAIL");
        jdbc.update(sql, id, 1, "EMAIL");
        jdbc.update(sql, id, 0, "PUSH");
        assertThatThrownBy(() -> jdbc.update(sql, id, 0, "EMAIL"))
                .isInstanceOf(DuplicateKeyException.class);
    }

    @Test
    void deletingOwnerRemovesSubscriptionsAndNotifications() {
        long userId = createUser();
        long id = createSubscription(userId, 299);
        jdbc.update("""
                INSERT INTO notification_log (subscription_id, charge_date, channel)
                VALUES (?, CURRENT_DATE, 'EMAIL')
                """, id);
        jdbc.update("DELETE FROM users WHERE id = ?", userId);
        assertThat(jdbc.queryForObject(
                "SELECT count(*) FROM subscriptions WHERE id = ?", Long.class, id)).isZero();
        assertThat(jdbc.queryForObject(
                "SELECT count(*) FROM notification_log WHERE subscription_id = ?", Long.class, id)).isZero();
    }

    private long createUser() {
        return jdbc.queryForObject("""
                INSERT INTO users (email, password_hash)
                VALUES ('schema-test@example.invalid', 'test-hash') RETURNING id
                """, Long.class);
    }

    private long createSubscription(long userId, int amount) {
        return jdbc.queryForObject("""
                INSERT INTO subscriptions (user_id, name, amount, next_charge_date, source)
                VALUES (?, 'Example', ?, CURRENT_DATE, 'MANUAL') RETURNING id
                """, Long.class, userId, amount);
    }
}
