package fr.formation.musicstore.mapper;

import fr.formation.musicstore.dto.LignePanierDTO;
import fr.formation.musicstore.dto.PanierDTO;
import fr.formation.musicstore.entity.Panier;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class PanierMapper {

    private final InstrumentMapper instrumentMapper;

    public PanierDTO toDto(Panier panier) {
        var articles = panier.getArticles().stream()
                .map(ligne -> new LignePanierDTO(instrumentMapper.toDto(ligne.instrument()),
                        ligne.quantite(), ligne.sousTotal()))
                .toList();
        return new PanierDTO(panier.getId(), panier.getClientId(), articles, panier.getMontantTotal());
    }
}
