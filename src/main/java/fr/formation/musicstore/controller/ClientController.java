package fr.formation.musicstore.controller;

import java.net.URI;
import java.util.List;

import fr.formation.musicstore.dto.ClientDTO;
import fr.formation.musicstore.service.ClientService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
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
@PreAuthorize("hasRole('ADMIN')")
@RequestMapping("/api/clients")
@RequiredArgsConstructor
public class ClientController {

    private final ClientService service;

    @GetMapping
    public List<ClientDTO> consulterTous() {
        return service.consulterTous();
    }

    @GetMapping("/recherche")
    public ClientDTO consulterParEmail(@RequestParam @NotBlank @Email @Size(max = 255) String email) {
        return service.consulterParEmail(email);
    }

    @GetMapping("/{id}")
    @PreAuthorize("@ownership.client(#id, authentication)")
    public ClientDTO consulter(@PathVariable Long id) {
        return service.consulter(id);
    }

    @PostMapping
    public ResponseEntity<ClientDTO> creer(@Valid @RequestBody ClientDTO dto) {
        ClientDTO created = service.creer(dto);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    @PreAuthorize("@ownership.client(#id, authentication)")
    public ClientDTO modifier(@PathVariable Long id, @Valid @RequestBody ClientDTO dto) {
        return service.modifier(id, dto);
    }
}
