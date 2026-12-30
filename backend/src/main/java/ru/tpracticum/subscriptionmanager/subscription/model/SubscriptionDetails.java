package ru.tpracticum.subscriptionmanager.subscription.model;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

@Getter
@ToString
@EqualsAndHashCode
public final class SubscriptionDetails {

    private final String name;
    private final BigDecimal amount;
    private final String currency;
    private final BillingSchedule schedule;
    private final SubscriptionStatus status;

    public SubscriptionDetails(String name, BigDecimal amount,
                               String currency, BillingSchedule schedule,
                               SubscriptionStatus status) {

        Objects.requireNonNull(name, "Subscription name cannot be null");
        Objects.requireNonNull(amount, "Subscription amount cannot be null");
        Objects.requireNonNull(currency, "Currency cannot be null");
        Objects.requireNonNull(schedule, "Billing schedule cannot be null");
        Objects.requireNonNull(status, "Subscription status cannot be null");

        String normalizedName = name.strip();

        if (normalizedName.isEmpty() || normalizedName.length() > 100) {
            throw new IllegalArgumentException("Invalid subscription name");
        }

        if (amount.signum() < 0
                || amount.stripTrailingZeros().scale() > 2
                || amount.compareTo(BigDecimal.TEN.pow(10)) >= 0) {
            throw new IllegalArgumentException(
                    "Expected a non-negative amount fitting NUMERIC(12,2)"
            );
        }

        if (!currency.matches("[A-Z]{3}")) {
            throw new IllegalArgumentException("Invalid currency code");
        }

        this.name = normalizedName;
        this.amount = amount.setScale(2, RoundingMode.UNNECESSARY);
        this.currency = currency;
        this.schedule = schedule;
        this.status = status;
    }
}
