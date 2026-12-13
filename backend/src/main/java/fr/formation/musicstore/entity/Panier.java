package fr.formation.musicstore.entity;

import java.math.BigDecimal;
import java.util.List;

import lombok.Value;
import lombok.With;

@Value
@With
public class Panier {

    Long id;
    Long clientId;
    List<LignePanier> articles;

    public Panier(Long id, Long clientId, List<LignePanier> articles) {
        this.id = id;
        this.clientId = clientId;
        this.articles = List.copyOf(articles);
    }

    public BigDecimal getMontantTotal() {
        return articles.stream().map(LignePanier::sousTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
