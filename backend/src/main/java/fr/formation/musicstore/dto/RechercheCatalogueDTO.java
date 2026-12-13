package fr.formation.musicstore.dto;

import java.math.BigDecimal;
import fr.formation.musicstore.entity.TypeInstrument;
import jakarta.validation.constraints.*;
import org.springframework.data.domain.Sort;

public record RechercheCatalogueDTO(
        @Size(max = 255, message = "La marque ne doit pas depasser 255 caracteres")
        @Pattern(regexp = ".*\\S.*", message = "La marque ne peut pas etre vide") String marque,
        TypeInstrument type,
        @DecimalMin(value = "0.00", message = "Le prix minimum doit etre positif ou nul")
        @Digits(integer = 10, fraction = 2, message = "Le prix minimum doit avoir au plus 10 chiffres entiers et 2 decimales")
        BigDecimal minimum,
        @PositiveOrZero(message = "Le seuil doit etre positif ou nul") Integer seuil,
        @PositiveOrZero(message = "Le numero de page doit etre positif ou nul")
        @Max(value = 1000000, message = "Le numero de page ne doit pas depasser 1000000") Integer page,
        @Min(value = 1, message = "La taille de page doit etre comprise entre 1 et 100")
        @Max(value = 100, message = "La taille de page doit etre comprise entre 1 et 100") Integer taille,
        @Pattern(regexp = "id|nom|marque|prix|quantiteStock",
                message = "Le tri doit etre id, nom, marque, prix ou quantiteStock") String tri,
        Sort.Direction direction,
        @Size(max = 255, message = "La recherche ne doit pas depasser 255 caracteres") String recherche,
        @DecimalMin(value = "0.00", message = "Le prix maximum doit etre positif ou nul")
        @Digits(integer = 10, fraction = 2, message = "Le prix maximum doit avoir au plus 10 chiffres entiers et 2 decimales")
        BigDecimal maximum,
        Boolean disponible) {
}
