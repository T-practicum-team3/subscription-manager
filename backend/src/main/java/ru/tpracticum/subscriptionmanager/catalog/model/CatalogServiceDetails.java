package ru.tpracticum.subscriptionmanager.catalog.model;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;
import ru.tpracticum.subscriptionmanager.subscription.model.PeriodUnit;

import java.math.BigDecimal;

@Getter
@AllArgsConstructor
@EqualsAndHashCode
@ToString
public final class CatalogServiceDetails {

    private final String name;
    private final String category;
    private final BigDecimal defaultAmount;
    private final String defaultCurrency;
    private final PeriodUnit defaultPeriodUnit;
    private final int defaultPeriodCount;
}