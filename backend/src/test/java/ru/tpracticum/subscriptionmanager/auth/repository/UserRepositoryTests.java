package ru.tpracticum.subscriptionmanager.auth.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.transaction.annotation.Transactional;
import ru.tpracticum.subscriptionmanager.TestcontainersConfiguration;
import ru.tpracticum.subscriptionmanager.auth.model.Role;
import ru.tpracticum.subscriptionmanager.auth.model.User;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
@Transactional
class UserRepositoryTests {

    @Autowired
    private UserRepository repository;

    @Test
    void shouldCreateUser() {
        User user = repository.create(
                "test@example.com",
                "test-hash"
        );

        assertThat(user.getId()).isPositive();
        assertThat(user.getEmail()).isEqualTo("test@example.com");
        assertThat(user.getPasswordHash()).isEqualTo("test-hash");
        assertThat(user.getRole()).isEqualTo(Role.USER);
        assertThat(user.getCreatedAt()).isNotNull();
    }

    @Test
    void shouldFindUserById() {
        User user = repository.create(
                "test@example.com",
                "test-hash"
        );

        assertThat(repository.findById(user.getId()))
                .contains(user);
    }

    @Test
    void shouldFindUserByEmailIgnoringCase() {
        User user = repository.create(
                " Test@Example.com ",
                "test-hash"
        );

        assertThat(user.getEmail()).isEqualTo("test@example.com");

        assertThat(repository.findByEmail("TEST@example.com"))
                .contains(user);
    }

    @Test
    void shouldCheckEmailExistence() {
        String email = "test@example.com";

        assertThat(repository.existsByEmail(email)).isFalse();

        repository.create(email, "test-hash");

        assertThat(repository.existsByEmail(email)).isTrue();
    }

    @Test
    void shouldReturnEmptyForMissingUser() {
        assertThat(repository.findById(-1)).isEmpty();

        assertThat(repository.findByEmail("missing@example.com"))
                .isEmpty();
    }

    @Test
    void shouldRejectDuplicateEmail() {
        repository.create("test@example.com", "test-hash");

        assertThatThrownBy(() ->
                repository.create("TEST@example.com", "another-hash")
        ).isInstanceOf(DuplicateKeyException.class);
    }

    @Test
    void shouldExcludeSensitiveDataFromToString() {
        User user = repository.create(
                "test@example.com",
                "test-hash"
        );

        assertThat(user.toString())
                .doesNotContain("test@example.com", "test-hash");
    }
}