package fr.formation.musicstore.entity;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "instruments")
@Getter
@Setter
@NoArgsConstructor
public class InstrumentJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Version
    private Long version;
    @Column(nullable = false)
    private String nom;
    @Column(nullable = false)
    private String marque;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TypeInstrument type;
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal prix;
    @Column(nullable = false)
    private int quantiteStock;
    @Lob
    private String description;
}
