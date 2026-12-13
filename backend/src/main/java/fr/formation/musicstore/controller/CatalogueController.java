package fr.formation.musicstore.controller;

import fr.formation.musicstore.dto.PageCatalogueDTO;
import fr.formation.musicstore.dto.RechercheCatalogueDTO;
import fr.formation.musicstore.service.CatalogueService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/instruments/catalogue")
@RequiredArgsConstructor
public class CatalogueController {
    private final CatalogueService service;
    @GetMapping
    public PageCatalogueDTO rechercher(@Valid @ParameterObject @ModelAttribute RechercheCatalogueDTO filtre) {
        return service.rechercher(filtre);
    }
}
