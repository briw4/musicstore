package fr.formation.musicstore.service;

import fr.formation.musicstore.config.AdminBootstrap;
import fr.formation.musicstore.entity.Role;
import fr.formation.musicstore.repository.CompteRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import static org.assertj.core.api.Assertions.*;

@SpringBootTest(properties = {"spring.datasource.url=jdbc:h2:mem:bootstrap-${random.uuid};DB_CLOSE_DELAY=-1",
        "musicstore.demo.enabled=false", "musicstore.admin.email=admin@example.com",
        "musicstore.admin.password=Bootstrap-password-123"})
@ActiveProfiles("bootstrap-test")
class AdminBootstrapTests {
    @Autowired private CompteRepository comptes;
    @Autowired private AdminBootstrap bootstrap;
    @Autowired private PasswordEncoder encoder;

    @Test
    void initialAdminIsHashedAndRepeatedStartupDoesNotDuplicateIt() {
        var account = comptes.findByClientEmail("admin@example.com").orElseThrow();
        assertThat(account.getRole()).isEqualTo(Role.ADMIN);
        assertThat(encoder.matches("Bootstrap-password-123", account.getPasswordHash())).isTrue();
        bootstrap.run(null);
        assertThat(comptes.count()).isEqualTo(1);
    }

    @Test
    void bootstrapCannotPromoteAnExistingClientAccount() {
        var account = comptes.findByClientEmail("admin@example.com").orElseThrow();
        account.setRole(Role.CLIENT);
        comptes.saveAndFlush(account);
        try {
            assertThatThrownBy(() -> bootstrap.run(null)).isInstanceOf(IllegalStateException.class);
            assertThat(comptes.findById(account.getId()).orElseThrow().getRole()).isEqualTo(Role.CLIENT);
        } finally {
            var restored = comptes.findById(account.getId()).orElseThrow();
            restored.setRole(Role.ADMIN);
            comptes.saveAndFlush(restored);
        }
    }
}
