package fr.formation.musicstore.entity;

import java.math.BigDecimal;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Embeddable
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class ArticleCommande {
    @Column(nullable = false)
    private Long instrumentId;
    @Column(nullable = false)
    private String nom;
    @Column(nullable = false)
    private String marque;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TypeInstrument type;
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal prixUnitaire;
    @Column(nullable = false)
    private int quantite;

    public BigDecimal sousTotal() {
        return prixUnitaire.multiply(BigDecimal.valueOf(quantite));
    }
}
