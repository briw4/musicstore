package fr.formation.musicstore.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

public record InscriptionDTO(@NotNull @Valid ClientDTO client,
        @NotBlank @Size(min = 12, max = 128) @Schema(accessMode = Schema.AccessMode.WRITE_ONLY) String password) {
    @Override public String toString() { return "InscriptionDTO[redacted]"; }
}
