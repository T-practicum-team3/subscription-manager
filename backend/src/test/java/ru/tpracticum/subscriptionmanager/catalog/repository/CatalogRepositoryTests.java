package ru.tpracticum.subscriptionmanager.catalog.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.transaction.annotation.Transactional;
import ru.tpracticum.subscriptionmanager.TestcontainersConfiguration;
import ru.tpracticum.subscriptionmanager.catalog.model.CatalogService;
import ru.tpracticum.subscriptionmanager.catalog.model.CatalogServiceDetails;
import ru.tpracticum.subscriptionmanager.subscription.model.PeriodUnit;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
@Transactional
class CatalogRepositoryTests {

    @Autowired
    private CatalogRepository repository;

    private final CatalogServiceDetails details =
            new CatalogServiceDetails(
                    "Test Music",
                    "Music",
                    new BigDecimal("299.00"),
                    "RUB",
                    PeriodUnit.MONTH,
                    1
            );

    @Test
    void shouldCreateCatalogService() {
        CatalogService service = repository.create(details);

        assertThat(service.getId()).isPositive();
        assertThat(service.getDetails()).isEqualTo(details);
        assertThat(service.isActive()).isTrue();
        assertThat(service.getCreatedAt()).isNotNull();
        assertThat(service.getUpdatedAt()).isNotNull();
    }

    @Test
    void shouldFindServiceById() {
        CatalogService service = repository.create(details);

        assertThat(repository.findById(service.getId()))
                .contains(service);
    }

    @Test
    void shouldReturnEmptyForMissingService() {
        assertThat(repository.findById(-1)).isEmpty();
    }

    @Test
    void shouldReturnActiveServices() {
        CatalogService service = repository.create(details);

        assertThat(repository.findAllActive())
                .contains(service);
    }

    @Test
    void shouldHideInactiveServiceFromActiveCatalog() {
        CatalogService service = repository.create(details);
        long id = service.getId();

        assertThat(repository.setActive(id, false)).isTrue();

        assertThat(repository.findAllActive())
                .extracting(CatalogService::getId)
                .doesNotContain(id);

        assertThat(repository.findAll())
                .extracting(CatalogService::getId)
                .contains(id);

        assertThat(repository.findById(id)
                .orElseThrow()
                .isActive()).isFalse();
    }

    @Test
    void shouldReactivateService() {
        long id = repository.create(details).getId();

        repository.setActive(id, false);
        repository.setActive(id, true);

        assertThat(repository.findAllActive())
                .extracting(CatalogService::getId)
                .contains(id);
    }

    @Test
    void shouldUpdateServiceDetails() {
        long id = repository.create(details).getId();

        CatalogServiceDetails updatedDetails =
                new CatalogServiceDetails(
                        "Test Video",
                        "Video",
                        new BigDecimal("599.00"),
                        "RUB",
                        PeriodUnit.MONTH,
                        3
                );

        CatalogService updated = repository
                .update(id, updatedDetails)
                .orElseThrow();

        assertThat(updated.getId()).isEqualTo(id);
        assertThat(updated.getDetails()).isEqualTo(updatedDetails);

        assertThat(repository.findById(id))
                .contains(updated);
    }

    @Test
    void shouldPreserveInactiveStatusAfterUpdate() {
        long id = repository.create(details).getId();

        repository.setActive(id, false);

        CatalogService updated = repository
                .update(id, details)
                .orElseThrow();

        assertThat(updated.isActive()).isFalse();
    }

    @Test
    void shouldNotUpdateMissingService() {
        assertThat(repository.update(-1, details)).isEmpty();
    }

    @Test
    void shouldReturnFalseWhenChangingMissingServiceStatus() {
        assertThat(repository.setActive(-1, false)).isFalse();
    }

    @Test
    void shouldRejectDuplicateServiceName() {
        repository.create(details);

        assertThatThrownBy(() -> repository.create(details))
                .isInstanceOf(DuplicateKeyException.class);
    }
}