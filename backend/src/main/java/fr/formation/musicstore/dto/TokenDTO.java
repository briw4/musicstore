package fr.formation.musicstore.dto;

import fr.formation.musicstore.entity.Role;

public record TokenDTO(String accessToken, String tokenType, long expiresIn, Long clientId, Role role) {
    @Override public String toString() { return "TokenDTO[redacted]"; }
}
