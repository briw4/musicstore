package fr.formation.musicstore.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CreerPanierDTO(
        @NotNull(message = "Le client est obligatoire")
        @Positive(message = "L'identifiant du client doit etre positif") Long clientId) {
}
