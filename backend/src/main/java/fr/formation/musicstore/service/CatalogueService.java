package fr.formation.musicstore.service;

import java.util.ArrayList;
import java.util.Locale;
import fr.formation.musicstore.dto.*;
import fr.formation.musicstore.entity.InstrumentJpaEntity;
import fr.formation.musicstore.mapper.InstrumentMapper;
import fr.formation.musicstore.mapper.InstrumentPersistenceMapper;
import fr.formation.musicstore.repository.SpringDataInstrumentRepository;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CatalogueService {
    private final SpringDataInstrumentRepository instruments;
    private final InstrumentPersistenceMapper persistenceMapper;
    private final InstrumentMapper mapper;

    public PageCatalogueDTO rechercher(RechercheCatalogueDTO filtre) {
        Specification<InstrumentJpaEntity> specification = (root, query, builder) -> {
            var predicates = new ArrayList<Predicate>();
            if (filtre.marque() != null) predicates.add(builder.equal(builder.lower(root.get("marque")),
                    filtre.marque().strip().toLowerCase(Locale.ROOT)));
            if (filtre.type() != null) predicates.add(builder.equal(root.get("type"), filtre.type()));
            if (filtre.minimum() != null) predicates.add(builder.greaterThan(root.get("prix"), filtre.minimum()));
            if (filtre.seuil() != null) predicates.add(builder.lessThan(root.get("quantiteStock"), filtre.seuil()));
            if (filtre.maximum() != null) predicates.add(builder.lessThanOrEqualTo(root.get("prix"), filtre.maximum()));
            if (Boolean.TRUE.equals(filtre.disponible())) predicates.add(builder.greaterThan(root.get("quantiteStock"), 0));
            if (filtre.recherche() != null && !filtre.recherche().isBlank()) {
                String terme = filtre.recherche().strip().toLowerCase(Locale.ROOT)
                        .replace("!", "!!").replace("%", "!%").replace("_", "!_");
                predicates.add(builder.or(builder.like(builder.lower(root.get("nom")), "%" + terme + "%", '!'),
                        builder.like(builder.lower(root.get("marque")), "%" + terme + "%", '!')));
            }
            return builder.and(predicates.toArray(Predicate[]::new));
        };
        String champ = filtre.tri() == null ? "id" : filtre.tri();
        var direction = filtre.direction() == null ? Sort.Direction.ASC : filtre.direction();
        var tri = Sort.by(direction, champ);
        if (!champ.equals("id")) tri = tri.and(Sort.by("id"));
        var page = instruments.findAll(specification, PageRequest.of(filtre.page() == null ? 0 : filtre.page(),
                filtre.taille() == null ? 20 : filtre.taille(), tri));
        var contenu = page.getContent().stream().map(persistenceMapper::toDomain).map(mapper::toDto).toList();
        return new PageCatalogueDTO(contenu, page.getNumber(), page.getSize(), page.getTotalElements(), page.getTotalPages());
    }
}
