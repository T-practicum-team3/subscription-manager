package ru.tpracticum.subscriptionmanager.subscription.model;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;

import java.time.Instant;

@Getter
@ToString
@EqualsAndHashCode
@AllArgsConstructor
public final class Subscription {

    private final long id;
    private final long userId;
    private final Long catalogServiceId;
    private final SubscriptionSource source;
    private final SubscriptionDetails details;
    private final Instant createdAt;
    private final Instant updatedAt;
}