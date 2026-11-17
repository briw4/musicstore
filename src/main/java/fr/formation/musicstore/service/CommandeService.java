package fr.formation.musicstore.service;

import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import fr.formation.musicstore.dto.CommandeDTO;
import fr.formation.musicstore.exception.ResourceNotFoundException;
import fr.formation.musicstore.repository.PanierRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CommandeService {
    private final PanierRepository paniers;
    private final CommandeWriter writer;

    public CommandeDTO creer(Long panierId) {
        var result = new AtomicReference<CommandeDTO>();
        paniers.update(panierId, panier -> {
            result.set(writer.creer(panier));
            return panier.withArticles(List.of());
        }).orElseThrow(() -> new ResourceNotFoundException("Panier introuvable : " + panierId));
        return result.get();
    }
}
