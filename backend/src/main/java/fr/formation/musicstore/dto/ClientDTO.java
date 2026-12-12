package fr.formation.musicstore.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ClientDTO(
        @JsonProperty(access = JsonProperty.Access.READ_ONLY) Long id,
        @NotBlank(message = "Le nom est obligatoire")
        @Size(max = 255, message = "Le nom ne doit pas depasser 255 caracteres") String nom,
        @NotBlank(message = "Le prenom est obligatoire")
        @Size(max = 255, message = "Le prenom ne doit pas depasser 255 caracteres") String prenom,
        @NotBlank(message = "L'email est obligatoire")
        @Email(message = "L'email doit etre valide")
        @Size(max = 255, message = "L'email ne doit pas depasser 255 caracteres")
        String email,
        @Size(max = 255, message = "Le telephone ne doit pas depasser 255 caracteres") String telephone) {
}
