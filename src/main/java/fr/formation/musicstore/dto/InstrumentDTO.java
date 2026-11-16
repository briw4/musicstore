package fr.formation.musicstore.dto;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonProperty;
import fr.formation.musicstore.entity.TypeInstrument;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record InstrumentDTO(
        @JsonProperty(access = JsonProperty.Access.READ_ONLY) Long id,
        @NotBlank(message = "Le nom est obligatoire") String nom,
        @NotBlank(message = "La marque est obligatoire") String marque,
        @NotNull(message = "Le type est obligatoire") TypeInstrument type,
        @NotNull(message = "Le prix est obligatoire")
        @DecimalMin(value = "0.00", message = "Le prix doit etre positif ou nul")
        @Digits(integer = 10, fraction = 2, message = "Le prix doit avoir au plus 10 chiffres entiers et 2 decimales")
        BigDecimal prix,
        @NotNull(message = "La quantite en stock est obligatoire")
        @PositiveOrZero(message = "La quantite en stock doit etre positive ou nulle")
        Integer quantiteStock,
        String description) {
}
