package fr.formation.musicstore.repository;

import java.util.Optional;

import fr.formation.musicstore.entity.ClientJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataClientRepository extends JpaRepository<ClientJpaEntity, Long> {

    Optional<ClientJpaEntity> findByEmail(String email);
}
