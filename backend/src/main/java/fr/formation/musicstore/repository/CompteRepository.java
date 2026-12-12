package fr.formation.musicstore.repository;

import java.util.Optional;
import fr.formation.musicstore.entity.CompteUtilisateur;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CompteRepository extends JpaRepository<CompteUtilisateur, Long> {
    Optional<CompteUtilisateur> findByClientEmail(String email);
}
