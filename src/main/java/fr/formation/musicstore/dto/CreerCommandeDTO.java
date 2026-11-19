package fr.formation.musicstore.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CreerCommandeDTO(
        @NotNull(message = "Le panier est obligatoire")
        @Positive(message = "L'identifiant du panier doit etre positif") Long panierId) {
}
