package fr.formation.musicstore.service;

import fr.formation.musicstore.repository.CommandeRepository;
import fr.formation.musicstore.repository.PanierRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component("ownership")
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class Ownership {
    private final PanierRepository paniers;
    private final CommandeRepository commandes;

    public boolean client(Long id, Authentication authentication) {
        if (admin(authentication)) return true;
        if (authentication == null || !(authentication.getPrincipal() instanceof Jwt jwt)) return false;
        Object value = jwt.getClaim("clientId");
        return value instanceof Number number && id != null && number.longValue() == id.longValue();
    }

    public boolean panier(Long id, Authentication authentication) {
        if (admin(authentication)) return true;
        return paniers.findById(id).map(panier -> client(panier.getClientId(), authentication)).orElse(true);
    }

    public boolean commande(Long id, Authentication authentication) {
        if (admin(authentication)) return true;
        return commandes.findById(id).map(commande -> client(commande.getClient().getId(), authentication)).orElse(true);
    }

    private boolean admin(Authentication authentication) {
        return authentication != null && authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
    }
}
