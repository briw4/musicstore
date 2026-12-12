package fr.formation.musicstore.mapper;

import fr.formation.musicstore.dto.ArticleCommandeDTO;
import fr.formation.musicstore.dto.CommandeDTO;
import fr.formation.musicstore.entity.Commande;
import org.springframework.stereotype.Component;

@Component
public class CommandeMapper {
    public CommandeDTO toDto(Commande commande) {
        var articles = commande.getArticles().stream().map(article -> new ArticleCommandeDTO(
                article.getInstrumentId(), article.getNom(), article.getMarque(), article.getType(),
                article.getPrixUnitaire(), article.getQuantite(), article.sousTotal())).toList();
        return new CommandeDTO(commande.getId(), commande.getClient().getId(), commande.getDateCommande(),
                commande.getMontant(), commande.getStatut(), articles);
    }
}
