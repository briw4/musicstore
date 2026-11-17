package fr.formation.musicstore.controller;

import java.math.BigDecimal;
import java.net.URI;
import java.util.List;

import fr.formation.musicstore.dto.InstrumentDTO;
import fr.formation.musicstore.entity.TypeInstrument;
import fr.formation.musicstore.service.InstrumentService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/instruments")
@RequiredArgsConstructor
public class InstrumentController {

    private final InstrumentService service;

    @GetMapping
    public List<InstrumentDTO> consulterTous() {
        return service.consulterTous();
    }

    @GetMapping("/recherche/marque")
    public List<InstrumentDTO> rechercherParMarque(@RequestParam @NotBlank @Size(max = 255) String marque) {
        return service.rechercherParMarque(marque);
    }

    @GetMapping("/recherche/type")
    public List<InstrumentDTO> rechercherParType(@RequestParam TypeInstrument type) {
        return service.rechercherParType(type);
    }

    @GetMapping("/recherche/prix")
    public List<InstrumentDTO> rechercherPrixSuperieur(
            @RequestParam @DecimalMin("0.00") @Digits(integer = 10, fraction = 2) BigDecimal minimum) {
        return service.rechercherPrixSuperieur(minimum);
    }

    @GetMapping("/recherche/stock")
    public List<InstrumentDTO> rechercherStockFaible(@RequestParam @PositiveOrZero int seuil) {
        return service.rechercherStockFaible(seuil);
    }

    @GetMapping("/{id}")
    public InstrumentDTO consulter(@PathVariable Long id) {
        return service.consulter(id);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<InstrumentDTO> ajouter(@Valid @RequestBody InstrumentDTO dto) {
        InstrumentDTO created = service.ajouter(dto);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public InstrumentDTO modifier(@PathVariable Long id, @Valid @RequestBody InstrumentDTO dto) {
        return service.modifier(id, dto);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        service.supprimer(id);
        return ResponseEntity.noContent().build();
    }
}
