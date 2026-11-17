package fr.formation.musicstore.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

public record ConnexionDTO(@NotBlank @Email @Size(max = 255) String email,
        @NotBlank @Size(max = 128) @Schema(accessMode = Schema.AccessMode.WRITE_ONLY) String password) {
    @Override public String toString() { return "ConnexionDTO[redacted]"; }
}
