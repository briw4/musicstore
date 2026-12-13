package fr.formation.musicstore.controller;

import fr.formation.musicstore.dto.*;
import fr.formation.musicstore.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService service;

    @PostMapping("/inscription")
    @ResponseStatus(HttpStatus.CREATED)
    public TokenDTO inscrire(@Valid @RequestBody InscriptionDTO dto) {
        return service.inscrire(dto);
    }

    @PostMapping("/connexion")
    public TokenDTO connecter(@Valid @RequestBody ConnexionDTO dto) {
        return service.connecter(dto);
    }
}
