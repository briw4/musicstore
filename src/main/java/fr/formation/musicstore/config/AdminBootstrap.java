package fr.formation.musicstore.config;

import fr.formation.musicstore.dto.ConnexionDTO;
import fr.formation.musicstore.entity.*;
import fr.formation.musicstore.mapper.ClientPersistenceMapper;
import fr.formation.musicstore.repository.*;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Profile("!test & !restart-check")
@Order(-10)
@RequiredArgsConstructor
public class AdminBootstrap implements ApplicationRunner {
    private final CompteRepository comptes;
    private final ClientRepository clients;
    private final SpringDataClientRepository clientRows;
    private final ClientPersistenceMapper mapper;
    private final PasswordEncoder encoder;
    private final Validator validator;
    @Value("${musicstore.admin.email:}") private String email;
    @Value("${musicstore.admin.password:}") private String password;

    @Override
    @Transactional
    public void run(ApplicationArguments arguments) {
        if (email.isEmpty() && password.isEmpty()) return;
        if (password.length() < 12 || !validator.validate(new ConnexionDTO(email, password)).isEmpty()) {
            throw new IllegalArgumentException("Configurer un email administrateur valide et un mot de passe de 12 a 128 caracteres");
        }
        String normalized = mapper.normaliserEmail(email);
        var existing = comptes.findByClientEmail(normalized);
        if (existing.isPresent()) {
            if (existing.get().getRole() != Role.ADMIN) {
                throw new IllegalStateException("Cette adresse appartient deja a un compte non administrateur");
            }
            return;
        }
        var client = clients.findByEmail(normalized).orElseGet(() -> clients.create(
                new Client(null, "Administrateur", "Magasin", normalized, null)));
        var compte = new CompteUtilisateur();
        compte.setClient(clientRows.findById(client.getId()).orElseThrow());
        compte.setPasswordHash(encoder.encode(password));
        compte.setRole(Role.ADMIN);
        comptes.saveAndFlush(compte);
    }
}
