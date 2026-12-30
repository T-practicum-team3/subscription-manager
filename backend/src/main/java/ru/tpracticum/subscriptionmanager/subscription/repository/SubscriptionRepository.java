package ru.tpracticum.subscriptionmanager.subscription.repository;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import ru.tpracticum.subscriptionmanager.subscription.model.BillingSchedule;
import ru.tpracticum.subscriptionmanager.subscription.model.Subscription;
import ru.tpracticum.subscriptionmanager.subscription.model.SubscriptionDetails;
import ru.tpracticum.subscriptionmanager.subscription.model.SubscriptionSource;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class SubscriptionRepository {

    private final JdbcTemplate jdbc;
    private final SubscriptionRowMapper mapper;

    public Subscription create(long userId,
                               Long catalogServiceId,
                               SubscriptionSource source,
                               SubscriptionDetails details) {

        requirePositiveAmount(details);

        BillingSchedule schedule = details.getSchedule();

        String sql = """
                INSERT INTO subscriptions (
                    user_id,
                    catalog_service_id,
                    source,
                    name,
                    amount,
                    currency,
                    period_unit,
                    period_count,
                    next_charge_date,
                    billing_day,
                    status
                )
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                RETURNING *
                """;

        return jdbc.queryForObject(
                sql,
                mapper,
                userId,
                catalogServiceId,
                source.name(),
                details.getName(),
                details.getAmount(),
                details.getCurrency(),
                schedule.getUnit().name(),
                schedule.getCount(),
                schedule.getNextChargeDate(),
                schedule.getBillingDay(),
                details.getStatus().name()
        );
    }

    public List<Subscription> findAll(long userId) {

        String sql = """
                SELECT *
                FROM subscriptions
                WHERE user_id = ?
                ORDER BY next_charge_date, id
                """;

        return jdbc.query(sql, mapper, userId);
    }

    public Optional<Subscription> findById(long userId, long id) {

        String sql = """
                SELECT *
                FROM subscriptions
                WHERE user_id = ? AND id = ?
                """;

        return jdbc.query(sql, mapper, userId, id)
                .stream()
                .findFirst();
    }

    public Optional<Subscription> update(long userId,
                                         long id,
                                         SubscriptionDetails details) {

        requirePositiveAmount(details);

        BillingSchedule schedule = details.getSchedule();

        String sql = """
                UPDATE subscriptions
                SET name = ?,
                    amount = ?,
                    currency = ?,
                    period_unit = ?,
                    period_count = ?,
                    next_charge_date = ?,
                    billing_day = ?,
                    status = ?,
                    updated_at = clock_timestamp()
                WHERE user_id = ? AND id = ?
                RETURNING *
                """;

        return jdbc.query(
                sql,
                mapper,
                details.getName(),
                details.getAmount(),
                details.getCurrency(),
                schedule.getUnit().name(),
                schedule.getCount(),
                schedule.getNextChargeDate(),
                schedule.getBillingDay(),
                details.getStatus().name(),
                userId,
                id
        ).stream().findFirst();
    }

    public boolean delete(long userId, long id) {

        String sql = """
                DELETE FROM subscriptions
                WHERE user_id = ? AND id = ?
                """;

        return jdbc.update(sql, userId, id) == 1;
    }

    private static void requirePositiveAmount(SubscriptionDetails details) {
        if (details.getAmount().signum() <= 0) {
            throw new IllegalArgumentException(
                    "Subscription amount must be positive"
            );
        }
    }
}
