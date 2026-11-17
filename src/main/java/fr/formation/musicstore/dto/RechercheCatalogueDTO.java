package fr.formation.musicstore.dto;

import java.math.BigDecimal;
import fr.formation.musicstore.entity.TypeInstrument;
import jakarta.validation.constraints.*;
import org.springframework.data.domain.Sort;

public record RechercheCatalogueDTO(
        @Size(max = 255) @Pattern(regexp = ".*\\S.*") String marque,
        TypeInstrument type,
        @DecimalMin("0.00") @Digits(integer = 10, fraction = 2) BigDecimal minimum,
        @PositiveOrZero Integer seuil,
        @PositiveOrZero @Max(1000000) Integer page,
        @Min(1) @Max(100) Integer taille,
        @Pattern(regexp = "id|nom|marque|prix|quantiteStock") String tri,
        Sort.Direction direction,
        @Size(max = 255) String recherche,
        @DecimalMin("0.00") @Digits(integer = 10, fraction = 2) BigDecimal maximum,
        Boolean disponible) {
}
