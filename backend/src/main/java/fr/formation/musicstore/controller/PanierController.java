package fr.formation.musicstore.controller;

import java.math.BigDecimal;
import java.net.URI;

import fr.formation.musicstore.dto.AjouterInstrumentPanierDTO;
import fr.formation.musicstore.dto.CreerPanierDTO;
import fr.formation.musicstore.dto.PanierDTO;
import fr.formation.musicstore.dto.QuantitePanierDTO;
import fr.formation.musicstore.service.PanierService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/paniers")
@RequiredArgsConstructor
public class PanierController {

    private final PanierService service;

    @PostMapping
    @PreAuthorize("@ownership.client(#dto.clientId(), authentication)")
    public ResponseEntity<PanierDTO> creer(@Valid @RequestBody CreerPanierDTO dto) {
        PanierDTO created = service.creer(dto.clientId());
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping("/{id}")
    @PreAuthorize("@ownership.panier(#id, authentication)")
    public PanierDTO consulter(@PathVariable Long id) {
        return service.consulter(id);
    }

    @GetMapping("/{id}/total")
    @PreAuthorize("@ownership.panier(#id, authentication)")
    public BigDecimal calculerTotal(@PathVariable Long id) {
        return service.calculerTotal(id);
    }

    @PostMapping("/{id}/instruments")
    @PreAuthorize("@ownership.panier(#id, authentication)")
    public PanierDTO ajouterInstrument(@PathVariable Long id, @Valid @RequestBody AjouterInstrumentPanierDTO dto) {
        return service.ajouterInstrument(id, dto.instrumentId(), dto.quantite());
    }

    @DeleteMapping("/{id}/instruments/{instrumentId}")
    @PreAuthorize("@ownership.panier(#id, authentication)")
    public PanierDTO retirerInstrument(@PathVariable Long id, @PathVariable Long instrumentId) {
        return service.retirerInstrument(id, instrumentId);
    }

    @PutMapping("/{id}/instruments/{instrumentId}")
    @PreAuthorize("@ownership.panier(#id, authentication)")
    public PanierDTO modifierQuantite(@PathVariable Long id, @PathVariable Long instrumentId,
            @Valid @RequestBody QuantitePanierDTO dto) {
        return service.modifierQuantite(id, instrumentId, dto.quantite());
    }
}
