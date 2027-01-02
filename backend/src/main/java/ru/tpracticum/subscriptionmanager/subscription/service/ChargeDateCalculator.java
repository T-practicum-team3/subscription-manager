package ru.tpracticum.subscriptionmanager.subscription.service;

import org.springframework.stereotype.Service;
import ru.tpracticum.subscriptionmanager.subscription.model.BillingSchedule;
import ru.tpracticum.subscriptionmanager.subscription.model.PeriodUnit;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;

@Service
public class ChargeDateCalculator {

    public BillingSchedule next(BillingSchedule schedule) {
        return advance(schedule, 1);
    }

    public BillingSchedule onOrAfter(BillingSchedule schedule, LocalDate from) {
        LocalDate start = schedule.getNextChargeDate();

        if (!start.isBefore(from)) {
            return schedule;
        }

        long units = switch (schedule.getUnit()) {
            case DAY -> ChronoUnit.DAYS.between(start, from);
            case WEEK -> ChronoUnit.WEEKS.between(start, from);
            case MONTH -> ChronoUnit.MONTHS.between(
                    YearMonth.from(start),
                    YearMonth.from(from)
            );
            case YEAR -> (long) from.getYear() - start.getYear();
        };

        BillingSchedule candidate = advance(
                schedule,
                units / schedule.getCount()
        );

        return candidate.getNextChargeDate().isBefore(from)
                ? next(candidate)
                : candidate;
    }

    private BillingSchedule advance(BillingSchedule schedule, long periods) {

        long step = periods * schedule.getCount();
        LocalDate start = schedule.getNextChargeDate();

        return switch (schedule.getUnit()) {

            case DAY -> new BillingSchedule(
                    start.plusDays(step),
                    schedule.getUnit(),
                    schedule.getCount()
            );

            case WEEK -> new BillingSchedule(
                    start.plusWeeks(step),
                    schedule.getUnit(),
                    schedule.getCount()
            );

            case MONTH, YEAR -> {

                long months = schedule.getUnit() == PeriodUnit.YEAR
                        ? step * 12
                        : step;

                YearMonth month = YearMonth.from(start).plusMonths(months);

                int day = Math.min(
                        schedule.getBillingDay(),
                        month.lengthOfMonth()
                );

                LocalDate date = month.atDay(day);

                yield new BillingSchedule(
                        date,
                        schedule.getUnit(),
                        schedule.getCount(),
                        schedule.getBillingDay()
                );
            }
        };
    }
}
