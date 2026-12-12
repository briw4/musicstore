package fr.formation.musicstore.entity;

import lombok.Value;
import lombok.With;

@Value
@With
public class Client {

    Long id;
    String nom;
    String prenom;
    String email;
    String telephone;
}
