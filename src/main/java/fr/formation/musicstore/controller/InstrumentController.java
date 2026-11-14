package fr.formation.musicstore.controller;

import java.net.URI;
import java.util.List;

import fr.formation.musicstore.dto.InstrumentDTO;
import fr.formation.musicstore.service.InstrumentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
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
@RequestMapping("/api/instruments")
@RequiredArgsConstructor
public class InstrumentController {

    private final InstrumentService service;

    @GetMapping
    public List<InstrumentDTO> consulterTous() {
        return service.consulterTous();
    }

    @GetMapping("/{id}")
    public InstrumentDTO consulter(@PathVariable Long id) {
        return service.consulter(id);
    }

    @PostMapping
    public ResponseEntity<InstrumentDTO> ajouter(@Valid @RequestBody InstrumentDTO dto) {
        InstrumentDTO created = service.ajouter(dto);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    public InstrumentDTO modifier(@PathVariable Long id, @Valid @RequestBody InstrumentDTO dto) {
        return service.modifier(id, dto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        service.supprimer(id);
        return ResponseEntity.noContent().build();
    }
}
