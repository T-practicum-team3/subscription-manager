package ru.tpracticum.subscriptionmanager.subscription.repository;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;
import ru.tpracticum.subscriptionmanager.subscription.model.BillingSchedule;
import ru.tpracticum.subscriptionmanager.subscription.model.PeriodUnit;
import ru.tpracticum.subscriptionmanager.subscription.model.Subscription;
import ru.tpracticum.subscriptionmanager.subscription.model.SubscriptionDetails;
import ru.tpracticum.subscriptionmanager.subscription.model.SubscriptionSource;
import ru.tpracticum.subscriptionmanager.subscription.model.SubscriptionStatus;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

@Component
public class SubscriptionRowMapper implements RowMapper<Subscription> {

    @Override
    public Subscription mapRow(ResultSet rs, int rowNum) throws SQLException {

        LocalDate nextChargeDate = rs.getObject("next_charge_date", LocalDate.class);
        Integer billingDay = rs.getObject("billing_day", Integer.class);

        PeriodUnit periodUnit = PeriodUnit.valueOf(rs.getString("period_unit"));
        SubscriptionStatus status = SubscriptionStatus.valueOf(rs.getString("status"));
        SubscriptionSource source = SubscriptionSource.valueOf(rs.getString("source"));

        BillingSchedule schedule = new BillingSchedule(
                nextChargeDate,
                periodUnit,
                rs.getInt("period_count"),
                billingDay
        );

        SubscriptionDetails details = new SubscriptionDetails(
                rs.getString("name"),
                rs.getBigDecimal("amount"),
                rs.getString("currency"),
                schedule,
                status
        );

        return new Subscription(
                rs.getLong("id"),
                rs.getLong("user_id"),
                rs.getObject("catalog_service_id", Long.class),
                source,
                details,
                rs.getTimestamp("created_at").toInstant(),
                rs.getTimestamp("updated_at").toInstant()
        );
    }
}
