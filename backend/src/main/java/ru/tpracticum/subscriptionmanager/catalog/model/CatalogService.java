package ru.tpracticum.subscriptionmanager.catalog.model;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;

import java.time.Instant;

@Getter
@AllArgsConstructor
@EqualsAndHashCode
@ToString
public final class CatalogService {

    private final long id;
    private final CatalogServiceDetails details;
    private final boolean active;
    private final Instant createdAt;
    private final Instant updatedAt;
}
