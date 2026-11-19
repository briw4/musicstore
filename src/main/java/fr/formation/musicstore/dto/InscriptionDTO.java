package fr.formation.musicstore.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

public record InscriptionDTO(
        @NotNull(message = "Les informations du client sont obligatoires") @Valid ClientDTO client,
        @NotBlank(message = "Le mot de passe est obligatoire")
        @Size(min = 12, max = 128, message = "Le mot de passe doit contenir entre 12 et 128 caracteres")
        @Schema(accessMode = Schema.AccessMode.WRITE_ONLY) String password) {
    @Override public String toString() { return "InscriptionDTO[redacted]"; }
}
