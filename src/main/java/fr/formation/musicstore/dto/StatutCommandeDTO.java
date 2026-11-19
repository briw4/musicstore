package fr.formation.musicstore.dto;

import fr.formation.musicstore.entity.StatutCommande;
import jakarta.validation.constraints.NotNull;

public record StatutCommandeDTO(@NotNull(message = "Le statut est obligatoire") StatutCommande statut) {
}
