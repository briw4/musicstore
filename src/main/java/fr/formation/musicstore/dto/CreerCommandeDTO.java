package fr.formation.musicstore.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CreerCommandeDTO(@NotNull @Positive Long panierId) {
}
