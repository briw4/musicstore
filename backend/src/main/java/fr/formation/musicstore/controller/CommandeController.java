package fr.formation.musicstore.controller;

import java.util.List;
import fr.formation.musicstore.dto.*;
import fr.formation.musicstore.service.CommandeService;
import fr.formation.musicstore.service.CommandeQueryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@PreAuthorize("hasRole('ADMIN')")
@RequestMapping("/api/commandes")
@RequiredArgsConstructor
public class CommandeController {
    private final CommandeService service;
    private final CommandeQueryService queries;

    @PostMapping
    @PreAuthorize("@ownership.panier(#dto.panierId(), authentication)")
    public ResponseEntity<CommandeDTO> creer(@Valid @RequestBody CreerCommandeDTO dto) {
        var created = service.creer(dto.panierId());
        var location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                .buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping
    public List<CommandeDTO> historique() {
        return queries.historique();
    }

    @GetMapping("/{id}")
    @PreAuthorize("@ownership.commande(#id, authentication)")
    public CommandeDTO consulter(@PathVariable Long id) {
        return queries.consulter(id);
    }

    @GetMapping("/client/{clientId}")
    @PreAuthorize("@ownership.client(#clientId, authentication)")
    public List<CommandeDTO> historiqueClient(@PathVariable Long clientId) {
        return queries.historiqueClient(clientId);
    }

    @PatchMapping("/{id}/statut")
    public CommandeDTO modifierStatut(@PathVariable Long id, @Valid @RequestBody StatutCommandeDTO dto) {
        return queries.modifierStatut(id, dto.statut());
    }
}
