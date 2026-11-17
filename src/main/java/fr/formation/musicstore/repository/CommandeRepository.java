package fr.formation.musicstore.repository;

import java.util.List;
import fr.formation.musicstore.entity.Commande;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CommandeRepository extends JpaRepository<Commande, Long> {
    List<Commande> findByClientIdOrderByIdAsc(Long clientId);
}
