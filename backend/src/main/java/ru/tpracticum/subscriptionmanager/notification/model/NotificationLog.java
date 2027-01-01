package ru.tpracticum.subscriptionmanager.notification.model;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;

import java.time.Instant;
import java.time.LocalDate;

@Getter
@AllArgsConstructor
@EqualsAndHashCode
@ToString
public final class NotificationLog {

    private final long id;
    private final long subscriptionId;
    private final LocalDate chargeDate;
    private final NotificationChannel channel;
    private final NotificationStatus status;
    private final int attempts;

    @ToString.Exclude
    private final String lastError;

    private final Instant createdAt;
    private final Instant sentAt;
}