package ru.tpracticum.subscriptionmanager.subscription.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import ru.tpracticum.subscriptionmanager.TestcontainersConfiguration;
import ru.tpracticum.subscriptionmanager.subscription.model.BillingSchedule;
import ru.tpracticum.subscriptionmanager.subscription.model.PeriodUnit;
import ru.tpracticum.subscriptionmanager.subscription.model.Subscription;
import ru.tpracticum.subscriptionmanager.subscription.model.SubscriptionDetails;
import ru.tpracticum.subscriptionmanager.subscription.model.SubscriptionSource;
import ru.tpracticum.subscriptionmanager.subscription.model.SubscriptionStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
@Transactional
class SubscriptionRepositoryTests {

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private SubscriptionRepository repository;

    private long userId;
    private long anotherUserId;

    private static final LocalDate CHARGE_DATE = LocalDate.of(2027, 1, 15);

    @BeforeEach
    void setUp() {
        userId = createUser("user@example.com");
        anotherUserId = createUser("another@example.com");
    }

    @Test
    void shouldCreateManualSubscription() {
        SubscriptionDetails details = createDetails(CHARGE_DATE);

        Subscription subscription = repository.create(
                userId,
                null,
                SubscriptionSource.MANUAL,
                details
        );

        assertThat(subscription.getId()).isPositive();
        assertThat(subscription.getUserId()).isEqualTo(userId);
        assertThat(subscription.getCatalogServiceId()).isNull();
        assertThat(subscription.getSource()).isEqualTo(SubscriptionSource.MANUAL);
        assertThat(subscription.getDetails()).isEqualTo(details);
        assertThat(subscription.getCreatedAt()).isNotNull();
        assertThat(subscription.getUpdatedAt()).isNotNull();
    }

    @Test
    void shouldCreateSubscriptionFromCatalog() {
        long catalogServiceId = createCatalogService();

        Subscription subscription = repository.create(
                userId,
                catalogServiceId,
                SubscriptionSource.CATALOG,
                createDetails(CHARGE_DATE)
        );

        assertThat(subscription.getCatalogServiceId()).isEqualTo(catalogServiceId);
        assertThat(subscription.getSource()).isEqualTo(SubscriptionSource.CATALOG);
    }

    @Test
    void shouldCreateImportedSubscription() {
        Subscription subscription = repository.create(
                userId,
                null,
                SubscriptionSource.IMPORT,
                createDetails(CHARGE_DATE)
        );

        assertThat(subscription.getSource()).isEqualTo(SubscriptionSource.IMPORT);
        assertThat(subscription.getCatalogServiceId()).isNull();
    }

    @Test
    void shouldFindSubscriptionById() {
        Subscription created = createSubscription(userId, CHARGE_DATE);

        Optional<Subscription> found = repository.findById(
                userId,
                created.getId()
        );

        assertThat(found).contains(created);
    }

    @Test
    void shouldReturnEmptyWhenSubscriptionDoesNotExist() {
        Optional<Subscription> result = repository.findById(userId, -1L);

        assertThat(result).isEmpty();
    }

    @Test
    void shouldReturnOnlyUserSubscriptionsSortedByChargeDate() {
        Subscription later = createSubscription(
                userId,
                LocalDate.of(2027, 3, 10)
        );

        Subscription earlier = createSubscription(
                userId,
                LocalDate.of(2027, 1, 10)
        );

        Subscription middle = createSubscription(
                userId,
                LocalDate.of(2027, 2, 10)
        );

        createSubscription(anotherUserId, CHARGE_DATE);

        List<Subscription> result = repository.findAll(userId);

        assertThat(result).containsExactly(earlier, middle, later);
    }

    @Test
    void shouldReturnEmptyListWhenUserHasNoSubscriptions() {
        List<Subscription> result = repository.findAll(userId);

        assertThat(result).isEmpty();
    }

    @Test
    void shouldUpdateSubscription() {
        Subscription created = createSubscription(userId, CHARGE_DATE);

        BillingSchedule newSchedule = new BillingSchedule(
                LocalDate.of(2027, 5, 20),
                PeriodUnit.MONTH,
                3
        );

        SubscriptionDetails newDetails = new SubscriptionDetails(
                "Updated subscription",
                new BigDecimal("599.00"),
                "RUB",
                newSchedule,
                SubscriptionStatus.PAUSED
        );

        Optional<Subscription> updated = repository.update(
                userId,
                created.getId(),
                newDetails
        );

        assertThat(updated).isPresent();

        Subscription result = updated.orElseThrow();

        assertThat(result.getId()).isEqualTo(created.getId());
        assertThat(result.getUserId()).isEqualTo(userId);
        assertThat(result.getDetails()).isEqualTo(newDetails);
        assertThat(result.getSource()).isEqualTo(created.getSource());
        assertThat(result.getCreatedAt()).isEqualTo(created.getCreatedAt());

        assertThat(repository.findById(userId, created.getId()))
                .contains(result);
    }

    @Test
    void shouldReturnEmptyWhenUpdatingNonexistentSubscription() {
        Optional<Subscription> result = repository.update(
                userId,
                -1L,
                createDetails(CHARGE_DATE)
        );

        assertThat(result).isEmpty();
    }

    @Test
    void shouldDeleteSubscription() {
        Subscription created = createSubscription(userId, CHARGE_DATE);

        boolean deleted = repository.delete(userId, created.getId());

        assertThat(deleted).isTrue();

        assertThat(repository.findById(userId, created.getId()))
                .isEmpty();
    }

    @Test
    void shouldReturnFalseWhenDeletingNonexistentSubscription() {
        boolean deleted = repository.delete(userId, -1L);

        assertThat(deleted).isFalse();
    }

    @Test
    void shouldNotFindAnotherUsersSubscription() {
        Subscription created = createSubscription(userId, CHARGE_DATE);

        Optional<Subscription> result = repository.findById(
                anotherUserId,
                created.getId()
        );

        assertThat(result).isEmpty();
    }

    @Test
    void shouldNotUpdateAnotherUsersSubscription() {
        Subscription created = createSubscription(userId, CHARGE_DATE);

        Optional<Subscription> result = repository.update(
                anotherUserId,
                created.getId(),
                createDetails(LocalDate.of(2027, 5, 10))
        );

        assertThat(result).isEmpty();

        assertThat(repository.findById(userId, created.getId()))
                .contains(created);
    }

    @Test
    void shouldNotDeleteAnotherUsersSubscription() {
        Subscription created = createSubscription(userId, CHARGE_DATE);

        boolean deleted = repository.delete(
                anotherUserId,
                created.getId()
        );

        assertThat(deleted).isFalse();

        assertThat(repository.findById(userId, created.getId()))
                .contains(created);
    }

    @Test
    void shouldPreserveOriginalBillingDay() {
        BillingSchedule schedule = new BillingSchedule(
                LocalDate.of(2027, 2, 28),
                PeriodUnit.MONTH,
                1,
                31
        );

        SubscriptionDetails details = createDetails(schedule);

        Subscription created = repository.create(
                userId,
                null,
                SubscriptionSource.MANUAL,
                details
        );

        Subscription found = repository.findById(userId, created.getId())
                .orElseThrow();

        assertThat(found.getDetails().getSchedule().getBillingDay())
                .isEqualTo(31);

        assertThat(found.getDetails().getSchedule().getNextChargeDate())
                .isEqualTo(LocalDate.of(2027, 2, 28));
    }

    @ParameterizedTest
    @EnumSource(value = PeriodUnit.class, names = {"DAY", "WEEK"})
    void shouldStoreNullBillingDayForDailyAndWeeklySubscriptions(
            PeriodUnit unit
    ) {
        BillingSchedule schedule = new BillingSchedule(
                CHARGE_DATE,
                unit,
                1
        );

        Subscription created = repository.create(
                userId,
                null,
                SubscriptionSource.MANUAL,
                createDetails(schedule)
        );

        Integer billingDay = jdbc.queryForObject(
                "SELECT billing_day FROM subscriptions WHERE id = ?",
                Integer.class,
                created.getId()
        );

        assertThat(billingDay).isNull();

        assertThat(created.getDetails().getSchedule().getBillingDay())
                .isNull();
    }

    @Test
    void shouldRejectZeroAmount() {
        SubscriptionDetails details = new SubscriptionDetails(
                "Test subscription",
                BigDecimal.ZERO,
                "RUB",
                new BillingSchedule(CHARGE_DATE, PeriodUnit.MONTH, 1),
                SubscriptionStatus.ACTIVE
        );

        assertThatThrownBy(() -> repository.create(
                userId,
                null,
                SubscriptionSource.MANUAL,
                details
        )).isInstanceOf(IllegalArgumentException.class);
    }

    private long createUser(String email) {
        String sql = """
                INSERT INTO users (email, password_hash)
                VALUES (?, ?)
                RETURNING id
                """;

        return jdbc.queryForObject(
                sql,
                Long.class,
                email,
                "test-hash"
        );
    }

    private long createCatalogService() {
        String sql = """
                INSERT INTO catalog_services (name, category, default_amount)
                VALUES (?, ?, ?)
                RETURNING id
                """;

        return jdbc.queryForObject(
                sql,
                Long.class,
                "Test Service",
                "Music",
                new BigDecimal("299.00")
        );
    }

    private Subscription createSubscription(long ownerId, LocalDate date) {
        return repository.create(
                ownerId,
                null,
                SubscriptionSource.MANUAL,
                createDetails(date)
        );
    }

    private SubscriptionDetails createDetails(LocalDate date) {
        return createDetails(
                new BillingSchedule(date, PeriodUnit.MONTH, 1)
        );
    }

    private SubscriptionDetails createDetails(BillingSchedule schedule) {
        return new SubscriptionDetails(
                "Test subscription",
                new BigDecimal("299.00"),
                "RUB",
                schedule,
                SubscriptionStatus.ACTIVE
        );
    }
}