package ru.tpracticum.subscriptionmanager.catalog.repository;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;
import ru.tpracticum.subscriptionmanager.catalog.model.CatalogService;
import ru.tpracticum.subscriptionmanager.catalog.model.CatalogServiceDetails;
import ru.tpracticum.subscriptionmanager.subscription.model.PeriodUnit;

import java.sql.ResultSet;
import java.sql.SQLException;

@Component
public class CatalogRowMapper implements RowMapper<CatalogService> {

    @Override
    public CatalogService mapRow(ResultSet rs, int rowNum)
            throws SQLException {

        CatalogServiceDetails details = new CatalogServiceDetails(
                rs.getString("name"),
                rs.getString("category"),
                rs.getBigDecimal("default_amount"),
                rs.getString("default_currency"),
                PeriodUnit.valueOf(rs.getString("default_period_unit")),
                rs.getInt("default_period_count")
        );

        return new CatalogService(
                rs.getLong("id"),
                details,
                rs.getBoolean("is_active"),
                rs.getTimestamp("created_at").toInstant(),
                rs.getTimestamp("updated_at").toInstant()
        );
    }
}