package ru.tpracticum.subscriptionmanager.catalog.repository;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import ru.tpracticum.subscriptionmanager.catalog.model.CatalogService;
import ru.tpracticum.subscriptionmanager.catalog.model.CatalogServiceDetails;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class CatalogRepository {

    private final JdbcTemplate jdbc;
    private final CatalogRowMapper mapper;

    public CatalogService create(CatalogServiceDetails details) {

        String sql = """
                INSERT INTO catalog_services (
                    name,
                    category,
                    default_amount,
                    default_currency,
                    default_period_unit,
                    default_period_count
                )
                VALUES (?, ?, ?, ?, ?, ?)
                RETURNING *
                """;

        return jdbc.queryForObject(
                sql,
                mapper,
                details.getName(),
                details.getCategory(),
                details.getDefaultAmount(),
                details.getDefaultCurrency(),
                details.getDefaultPeriodUnit().name(),
                details.getDefaultPeriodCount()
        );
    }

    public List<CatalogService> findAllActive() {

        String sql = """
                SELECT *
                FROM catalog_services
                WHERE is_active = TRUE
                ORDER BY name, id
                """;

        return jdbc.query(sql, mapper);
    }

    public List<CatalogService> findAll() {

        String sql = """
                SELECT *
                FROM catalog_services
                ORDER BY name, id
                """;

        return jdbc.query(sql, mapper);
    }

    public Optional<CatalogService> findById(long id) {

        String sql = """
                SELECT *
                FROM catalog_services
                WHERE id = ?
                """;

        return jdbc.query(sql, mapper, id)
                .stream()
                .findFirst();
    }

    public Optional<CatalogService> update(
            long id,
            CatalogServiceDetails details
    ) {

        String sql = """
                UPDATE catalog_services
                SET name = ?,
                    category = ?,
                    default_amount = ?,
                    default_currency = ?,
                    default_period_unit = ?,
                    default_period_count = ?,
                    updated_at = clock_timestamp()
                WHERE id = ?
                RETURNING *
                """;

        return jdbc.query(
                sql,
                mapper,
                details.getName(),
                details.getCategory(),
                details.getDefaultAmount(),
                details.getDefaultCurrency(),
                details.getDefaultPeriodUnit().name(),
                details.getDefaultPeriodCount(),
                id
        ).stream().findFirst();
    }

    public boolean setActive(long id, boolean active) {

        String sql = """
                UPDATE catalog_services
                SET is_active = ?,
                    updated_at = clock_timestamp()
                WHERE id = ?
                """;

        return jdbc.update(sql, active, id) == 1;
    }
}