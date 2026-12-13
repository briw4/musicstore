package fr.formation.musicstore.repository;

import java.util.Optional;
import java.util.function.UnaryOperator;

import fr.formation.musicstore.entity.Panier;

public interface PanierRepository {

    Panier create(Panier panier);

    Optional<Panier> findById(Long id);

    Optional<Panier> update(Long id, UnaryOperator<Panier> operation);
}
