package fr.formation.musicstore.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record ClientDTO(
        @JsonProperty(access = JsonProperty.Access.READ_ONLY) Long id,
        String nom,
        String prenom,
        String email,
        String telephone) {
}
