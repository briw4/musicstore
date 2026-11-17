package fr.formation.musicstore.entity;

import java.math.BigDecimal;

import lombok.Value;
import lombok.With;

@Value
@With
public class Instrument {

    Long id;
    String nom;
    String marque;
    String type;
    BigDecimal prix;
    int quantiteStock;
    String description;
}
