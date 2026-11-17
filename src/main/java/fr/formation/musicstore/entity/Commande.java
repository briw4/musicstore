package fr.formation.musicstore.entity;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "commandes")
@Getter
@Setter
@NoArgsConstructor
public class Commande {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Version
    private Long version;
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private ClientJpaEntity client;
    @Column(nullable = false)
    private Instant dateCommande;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutCommande statut;
    @ElementCollection
    @CollectionTable(name = "commande_articles", joinColumns = @JoinColumn(name = "commande_id"))
    @OrderColumn(name = "position")
    private List<ArticleCommande> articles = new ArrayList<>();

    public BigDecimal getMontant() {
        return articles.stream().map(ArticleCommande::sousTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
