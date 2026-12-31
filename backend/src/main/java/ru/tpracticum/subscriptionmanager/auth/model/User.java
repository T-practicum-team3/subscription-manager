package ru.tpracticum.subscriptionmanager.auth.model;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;

import java.time.Instant;

@Getter
@AllArgsConstructor
@EqualsAndHashCode
@ToString
public final class User {

    private final long id;

    @ToString.Exclude
    private final String email;

    @ToString.Exclude
    private final String passwordHash;

    private final Role role;
    private final Instant createdAt;
}