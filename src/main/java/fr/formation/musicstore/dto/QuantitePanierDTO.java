package fr.formation.musicstore.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record QuantitePanierDTO(@NotNull @Positive Integer quantite) {
}
