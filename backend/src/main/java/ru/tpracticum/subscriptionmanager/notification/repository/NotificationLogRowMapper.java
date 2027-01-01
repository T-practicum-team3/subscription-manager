package ru.tpracticum.subscriptionmanager.notification.repository;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;
import ru.tpracticum.subscriptionmanager.notification.model.NotificationChannel;
import ru.tpracticum.subscriptionmanager.notification.model.NotificationLog;
import ru.tpracticum.subscriptionmanager.notification.model.NotificationStatus;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;

@Component
public class NotificationLogRowMapper
        implements RowMapper<NotificationLog> {

    @Override
    public NotificationLog mapRow(ResultSet rs, int rowNum)
            throws SQLException {

        Timestamp sentAt = rs.getTimestamp("sent_at");

        return new NotificationLog(
                rs.getLong("id"),
                rs.getLong("subscription_id"),
                rs.getObject("charge_date", LocalDate.class),
                NotificationChannel.valueOf(rs.getString("channel")),
                NotificationStatus.valueOf(rs.getString("status")),
                rs.getInt("attempts"),
                rs.getString("last_error"),
                rs.getTimestamp("created_at").toInstant(),
                sentAt == null ? null : sentAt.toInstant()
        );
    }
}