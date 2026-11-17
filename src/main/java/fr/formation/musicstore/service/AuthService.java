package fr.formation.musicstore.service;

import java.util.UUID;
import fr.formation.musicstore.dto.*;
import fr.formation.musicstore.entity.CompteUtilisateur;
import fr.formation.musicstore.entity.Role;
import fr.formation.musicstore.mapper.ClientPersistenceMapper;
import fr.formation.musicstore.repository.CompteRepository;
import fr.formation.musicstore.repository.SpringDataClientRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AuthService {
    private final CompteRepository comptes;
    private final SpringDataClientRepository clients;
    private final ClientService clientService;
    private final ClientPersistenceMapper mapper;
    private final PasswordEncoder encoder;
    private final TokenService tokens;
    private String invalidUserHash;

    @PostConstruct
    void initialiser() {
        invalidUserHash = encoder.encode(UUID.randomUUID().toString());
    }

    @Transactional
    public TokenDTO inscrire(InscriptionDTO dto) {
        var client = clientService.creer(dto.client());
        var compte = new CompteUtilisateur();
        compte.setClient(clients.findById(client.id()).orElseThrow());
        compte.setRole(Role.CLIENT);
        compte.setPasswordHash(encoder.encode(dto.password()));
        comptes.saveAndFlush(compte);
        return tokens.creer(compte);
    }

    public TokenDTO connecter(ConnexionDTO dto) {
        var compte = comptes.findByClientEmail(mapper.normaliserEmail(dto.email())).orElse(null);
        String hash = compte == null ? invalidUserHash : compte.getPasswordHash();
        boolean matches = encoder.matches(dto.password(), hash);
        if (compte == null || !matches) throw new BadCredentialsException("Identifiants invalides");
        return tokens.creer(compte);
    }
}
