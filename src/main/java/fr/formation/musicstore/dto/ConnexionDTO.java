package fr.formation.musicstore.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

public record ConnexionDTO(
        @NotBlank(message = "L'email est obligatoire")
        @Email(message = "L'email doit etre valide")
        @Size(max = 255, message = "L'email ne doit pas depasser 255 caracteres") String email,
        @NotBlank(message = "Le mot de passe est obligatoire")
        @Size(max = 128, message = "Le mot de passe ne doit pas depasser 128 caracteres")
        @Schema(accessMode = Schema.AccessMode.WRITE_ONLY) String password) {
    @Override public String toString() { return "ConnexionDTO[redacted]"; }
}
