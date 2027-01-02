package ru.tpracticum.subscriptionmanager.subscription.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import ru.tpracticum.subscriptionmanager.subscription.model.BillingSchedule;
import ru.tpracticum.subscriptionmanager.subscription.model.PeriodUnit;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ChargeDateCalculatorTest {
    private final ChargeDateCalculator calculator = new ChargeDateCalculator();

    @ParameterizedTest
    @CsvSource({
            "2027-01-31, MONTH, 1, 2027-02-28, 2027-03-31",
            "2028-01-30, MONTH, 1, 2028-02-29, 2028-03-30",
            "2027-02-28, MONTH, 1, 2027-03-28, 2027-04-28",
            "2027-01-31, MONTH, 3, 2027-04-30, 2027-07-31",
            "2028-02-29, YEAR,  1, 2029-02-28, 2030-02-28",
            "2027-12-29, WEEK,  2, 2028-01-12, 2028-01-26",
            "2027-12-30, DAY,   2, 2028-01-01, 2028-01-03"
    })
    void advancesTwice(LocalDate start, PeriodUnit unit, int count, LocalDate first, LocalDate second) {
        var next = calculator.next(new BillingSchedule(start, unit, count));
        assertThat(next.getNextChargeDate()).isEqualTo(first);
        assertThat(calculator.next(next).getNextChargeDate()).isEqualTo(second);
    }

    @ParameterizedTest
    @CsvSource({
            "2024-02-29, YEAR,  1, 2028-02-28, 2028-02-29",
            "2024-02-29, YEAR,  1, 2028-03-01, 2029-02-28",
            "2027-01-31, MONTH, 1, 2027-02-28, 2027-02-28",
            "2027-01-31, MONTH, 3, 2027-05-01, 2027-07-31",
            "2027-01-31, MONTH, 1, 2027-01-01, 2027-01-31",
            "2027-01-01, DAY,   3, 2027-01-08, 2027-01-10",
            "2027-01-01, WEEK,  2, 2027-01-15, 2027-01-15"
    })
    void includesBoundary(LocalDate start, PeriodUnit unit, int count, LocalDate from, LocalDate expected) {
        var schedule = new BillingSchedule(start, unit, count);
        assertThat(calculator.onOrAfter(schedule, from).getNextChargeDate()).isEqualTo(expected);
    }

    @Test
    void rejectsZeroPeriod() {
        assertThatThrownBy(() -> new BillingSchedule(LocalDate.of(2027, 1, 1), PeriodUnit.MONTH, 0))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void dailySubscriptionShouldNotHaveBillingDay() {
        BillingSchedule schedule = new BillingSchedule(
                LocalDate.of(2027, 1, 15),
                PeriodUnit.DAY,
                1
        );

        assertThat(schedule.getBillingDay()).isNull();
        assertThat(calculator.next(schedule).getBillingDay()).isNull();
    }

    @Test
    void weeklySubscriptionShouldNotHaveBillingDay() {
        BillingSchedule schedule = new BillingSchedule(
                LocalDate.of(2027, 1, 15),
                PeriodUnit.WEEK,
                1
        );

        assertThat(schedule.getBillingDay()).isNull();
        assertThat(calculator.next(schedule).getBillingDay()).isNull();
    }
}
