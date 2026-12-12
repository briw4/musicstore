package fr.formation.musicstore.service;

import java.util.List;
import fr.formation.musicstore.dto.CommandeDTO;
import fr.formation.musicstore.entity.StatutCommande;
import fr.formation.musicstore.exception.BusinessException;
import fr.formation.musicstore.exception.ResourceNotFoundException;
import fr.formation.musicstore.mapper.CommandeMapper;
import fr.formation.musicstore.repository.CommandeRepository;
import fr.formation.musicstore.repository.ClientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CommandeQueryService {
    private final CommandeRepository commandes;
    private final ClientRepository clients;
    private final CommandeMapper mapper;

    public CommandeDTO consulter(Long id) {
        return commandes.findById(id).map(mapper::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("Commande introuvable : " + id));
    }

    public List<CommandeDTO> historique() {
        return commandes.findAll(Sort.by("id")).stream().map(mapper::toDto).toList();
    }

    public List<CommandeDTO> historiqueClient(Long clientId) {
        if (clients.findById(clientId).isEmpty()) {
            throw new ResourceNotFoundException("Client introuvable : " + clientId);
        }
        return commandes.findByClientIdOrderByIdAsc(clientId).stream().map(mapper::toDto).toList();
    }

    @Transactional
    public CommandeDTO modifierStatut(Long id, StatutCommande statut) {
        var commande = commandes.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Commande introuvable : " + id));
        if (statut.ordinal() != commande.getStatut().ordinal() + 1) {
            throw new BusinessException("Transition de statut interdite");
        }
        commande.setStatut(statut);
        commandes.flush();
        return mapper.toDto(commande);
    }
}
