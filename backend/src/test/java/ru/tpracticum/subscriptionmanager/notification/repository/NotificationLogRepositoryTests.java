package ru.tpracticum.subscriptionmanager.notification.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import ru.tpracticum.subscriptionmanager.TestcontainersConfiguration;
import ru.tpracticum.subscriptionmanager.notification.model.NotificationChannel;
import ru.tpracticum.subscriptionmanager.notification.model.NotificationLog;
import ru.tpracticum.subscriptionmanager.notification.model.NotificationStatus;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
@Transactional
class NotificationLogRepositoryTests {

    @Autowired
    private NotificationLogRepository repository;

    @Autowired
    private JdbcTemplate jdbc;

    private long subscriptionId;

    private final LocalDate chargeDate = LocalDate.of(2027, 1, 15);

    @BeforeEach
    void setUp() {
        Long userId = jdbc.queryForObject("""
                INSERT INTO users (email, password_hash)
                VALUES ('test@example.com', 'test-hash')
                RETURNING id
                """, Long.class);

        subscriptionId = jdbc.queryForObject("""
                INSERT INTO subscriptions (
                    user_id,
                    name,
                    amount,
                    next_charge_date,
                    billing_day,
                    source
                )
                VALUES (?, 'Test Music', 299, ?, 15, 'MANUAL')
                RETURNING id
                """, Long.class, userId, chargeDate);
    }

    @Test
    void shouldCreatePendingNotification() {
        NotificationLog log = createNotification();

        assertThat(log.getId()).isPositive();
        assertThat(log.getSubscriptionId()).isEqualTo(subscriptionId);
        assertThat(log.getChargeDate()).isEqualTo(chargeDate);
        assertThat(log.getChannel()).isEqualTo(NotificationChannel.EMAIL);
        assertThat(log.getStatus()).isEqualTo(NotificationStatus.PENDING);
        assertThat(log.getAttempts()).isZero();
        assertThat(log.getLastError()).isNull();
        assertThat(log.getSentAt()).isNull();
        assertThat(log.getCreatedAt()).isNotNull();
    }

    @Test
    void shouldFindNotificationById() {
        NotificationLog log = createNotification();

        assertThat(repository.findById(log.getId()))
                .contains(log);
    }

    @Test
    void shouldFindNotificationByCharge() {
        NotificationLog log = createNotification();

        assertThat(repository.findByCharge(
                subscriptionId,
                chargeDate,
                NotificationChannel.EMAIL
        )).contains(log);
    }

    @Test
    void shouldNotCreateDuplicateNotification() {
        NotificationLog log = createNotification();

        assertThat(repository.createPending(
                subscriptionId,
                chargeDate,
                NotificationChannel.EMAIL
        )).isEmpty();

        assertThat(repository.findById(log.getId()))
                .contains(log);
    }

    @Test
    void shouldAllowDifferentChannels() {
        createNotification();

        assertThat(repository.createPending(
                subscriptionId,
                chargeDate,
                NotificationChannel.PUSH
        )).isPresent();
    }

    @Test
    void shouldAllowDifferentChargeDates() {
        createNotification();

        assertThat(repository.createPending(
                subscriptionId,
                chargeDate.plusMonths(1),
                NotificationChannel.EMAIL
        )).isPresent();
    }

    @Test
    void shouldMarkNotificationAsSent() {
        NotificationLog log = createNotification();

        assertThat(repository.markSent(log.getId())).isTrue();

        NotificationLog updated = repository
                .findById(log.getId())
                .orElseThrow();

        assertThat(updated.getStatus()).isEqualTo(NotificationStatus.SENT);
        assertThat(updated.getAttempts()).isEqualTo(1);
        assertThat(updated.getSentAt()).isNotNull();
        assertThat(updated.getLastError()).isNull();
    }

    @Test
    void shouldRecordFailure() {
        NotificationLog log = createNotification();

        assertThat(repository.recordFailure(
                log.getId(), "SMTP timeout"
        )).isTrue();

        NotificationLog updated = repository
                .findById(log.getId())
                .orElseThrow();

        assertThat(updated.getStatus()).isEqualTo(NotificationStatus.PENDING);
        assertThat(updated.getAttempts()).isEqualTo(1);
        assertThat(updated.getLastError()).isEqualTo("SMTP timeout");
        assertThat(updated.getSentAt()).isNull();
    }

    @Test
    void shouldClearErrorAfterSuccessfulRetry() {
        NotificationLog log = createNotification();

        repository.recordFailure(log.getId(), "SMTP timeout");
        repository.recordFailure(log.getId(), "Connection failed");
        repository.markSent(log.getId());

        NotificationLog updated = repository
                .findById(log.getId())
                .orElseThrow();

        assertThat(updated.getStatus()).isEqualTo(NotificationStatus.SENT);
        assertThat(updated.getAttempts()).isEqualTo(3);
        assertThat(updated.getLastError()).isNull();
        assertThat(updated.getSentAt()).isNotNull();
    }

    @Test
    void shouldNotMarkSentNotificationAgain() {
        NotificationLog log = createNotification();

        repository.markSent(log.getId());

        assertThat(repository.markSent(log.getId())).isFalse();

        assertThat(repository.findById(log.getId())
                .orElseThrow()
                .getAttempts()).isEqualTo(1);
    }

    @Test
    void shouldNotRecordFailureForSentNotification() {
        NotificationLog log = createNotification();

        repository.markSent(log.getId());

        NotificationLog sent = repository
                .findById(log.getId())
                .orElseThrow();

        assertThat(repository.recordFailure(
                log.getId(), "Late error"
        )).isFalse();

        assertThat(repository.findById(log.getId()))
                .contains(sent);
    }

    @Test
    void shouldNotCreateDuplicateAfterSuccessfulSend() {
        NotificationLog log = createNotification();

        repository.markSent(log.getId());

        assertThat(repository.createPending(
                subscriptionId,
                chargeDate,
                NotificationChannel.EMAIL
        )).isEmpty();
    }

    @Test
    void shouldHandleMissingNotification() {
        assertThat(repository.findById(-1)).isEmpty();
        assertThat(repository.markSent(-1)).isFalse();
        assertThat(repository.recordFailure(-1, "Error")).isFalse();
    }

    private NotificationLog createNotification() {
        return repository.createPending(
                subscriptionId,
                chargeDate,
                NotificationChannel.EMAIL
        ).orElseThrow();
    }
}