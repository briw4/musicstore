package fr.formation.musicstore.entity;

import java.math.BigDecimal;

public record LignePanier(Instrument instrument, int quantite) {

    public BigDecimal sousTotal() {
        return instrument.getPrix().multiply(BigDecimal.valueOf(quantite));
    }
}
