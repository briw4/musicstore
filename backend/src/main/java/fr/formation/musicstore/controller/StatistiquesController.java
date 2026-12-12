package fr.formation.musicstore.controller;

import fr.formation.musicstore.dto.StatistiquesCatalogueDTO;
import fr.formation.musicstore.service.StatistiquesService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@PreAuthorize("hasRole('ADMIN')")
@RequestMapping("/api/statistiques")
@RequiredArgsConstructor
public class StatistiquesController {
    private final StatistiquesService service;

    @GetMapping("/catalogue")
    public StatistiquesCatalogueDTO catalogue() {
        return service.catalogue();
    }
}
