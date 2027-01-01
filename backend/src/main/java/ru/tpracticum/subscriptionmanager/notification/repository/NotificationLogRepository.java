package ru.tpracticum.subscriptionmanager.notification.repository;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import ru.tpracticum.subscriptionmanager.notification.model.NotificationChannel;
import ru.tpracticum.subscriptionmanager.notification.model.NotificationLog;

import java.time.LocalDate;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class NotificationLogRepository {

    private final JdbcTemplate jdbc;
    private final NotificationLogRowMapper mapper;

    public Optional<NotificationLog> createPending(
            long subscriptionId,
            LocalDate chargeDate,
            NotificationChannel channel
    ) {

        String sql = """
                INSERT INTO notification_log (
                    subscription_id,
                    charge_date,
                    channel
                )
                VALUES (?, ?, ?)
                ON CONFLICT (subscription_id, charge_date, channel)
                DO NOTHING
                RETURNING *
                """;

        return jdbc.query(
                sql,
                mapper,
                subscriptionId,
                chargeDate,
                channel.name()
        ).stream().findFirst();
    }

    public Optional<NotificationLog> findById(long id) {

        String sql = """
                SELECT *
                FROM notification_log
                WHERE id = ?
                """;

        return jdbc.query(sql, mapper, id)
                .stream()
                .findFirst();
    }

    public Optional<NotificationLog> findByCharge(
            long subscriptionId,
            LocalDate chargeDate,
            NotificationChannel channel
    ) {

        String sql = """
                SELECT *
                FROM notification_log
                WHERE subscription_id = ?
                  AND charge_date = ?
                  AND channel = ?
                """;

        return jdbc.query(
                sql,
                mapper,
                subscriptionId,
                chargeDate,
                channel.name()
        ).stream().findFirst();
    }

    public boolean markSent(long id) {

        String sql = """
                UPDATE notification_log
                SET status = 'SENT',
                    attempts = attempts + 1,
                    sent_at = clock_timestamp(),
                    last_error = NULL
                WHERE id = ?
                  AND status = 'PENDING'
                """;

        return jdbc.update(sql, id) == 1;
    }

    public boolean recordFailure(long id, String error) {

        String sql = """
                UPDATE notification_log
                SET attempts = attempts + 1,
                    last_error = ?
                WHERE id = ?
                  AND status = 'PENDING'
                """;

        return jdbc.update(sql, error, id) == 1;
    }
}