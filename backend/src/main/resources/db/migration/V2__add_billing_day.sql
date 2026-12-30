-- Исходный день ежемесячного или ежегодного списания.
-- Для старых записей без него используем число из next_charge_date.
ALTER TABLE subscriptions ADD COLUMN billing_day SMALLINT
    CHECK (billing_day BETWEEN 1 AND 31);

UPDATE subscriptions
SET billing_day = EXTRACT(DAY FROM next_charge_date)::smallint
WHERE period_unit IN ('MONTH', 'YEAR');
