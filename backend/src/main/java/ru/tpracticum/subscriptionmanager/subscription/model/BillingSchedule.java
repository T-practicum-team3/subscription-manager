package ru.tpracticum.subscriptionmanager.subscription.model;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;

import java.time.LocalDate;
import java.util.Objects;

@Getter
@ToString
@EqualsAndHashCode
public final class BillingSchedule {

    private final LocalDate nextChargeDate;
    private final PeriodUnit unit;
    private final int count;
    private final Integer billingDay;

    public BillingSchedule(LocalDate nextChargeDate, PeriodUnit unit, int count) {
        this(nextChargeDate, unit, count, null);
    }

    public BillingSchedule(LocalDate nextChargeDate, PeriodUnit unit,
                           int count, Integer billingDay) {

        Objects.requireNonNull(nextChargeDate, "Next charge date cannot be null");
        Objects.requireNonNull(unit, "Period unit cannot be null");

        if (count < 1 || count > Short.MAX_VALUE) {
            throw new IllegalArgumentException("Invalid period count");
        }

        if (unit == PeriodUnit.MONTH || unit == PeriodUnit.YEAR) {

            if (billingDay == null) {
                billingDay = nextChargeDate.getDayOfMonth();
            }

            if (billingDay < 1 || billingDay > 31) {
                throw new IllegalArgumentException("Invalid billing day");
            }

            int actualDay = nextChargeDate.getDayOfMonth();
            int daysInMonth = nextChargeDate.lengthOfMonth();
            int expectedDay = Math.min(billingDay, daysInMonth);

            if (actualDay != expectedDay) {
                throw new IllegalArgumentException(
                        "Charge date does not match billing day"
                );
            }
        } else {
            billingDay = null;
        }

        this.nextChargeDate = nextChargeDate;
        this.unit = unit;
        this.count = count;
        this.billingDay = billingDay;
    }
}
