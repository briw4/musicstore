package fr.formation.musicstore.controller;

import java.util.List;

import fr.formation.musicstore.dto.ClientDTO;
import fr.formation.musicstore.service.ClientService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/clients")
@RequiredArgsConstructor
public class ClientController {

    private final ClientService service;

    @GetMapping
    public List<ClientDTO> consulterTous() {
        return service.consulterTous();
    }
}
