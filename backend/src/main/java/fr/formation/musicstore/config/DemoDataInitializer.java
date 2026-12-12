package fr.formation.musicstore.config;

import java.math.BigDecimal;
import java.util.ArrayList;
import fr.formation.musicstore.entity.*;
import fr.formation.musicstore.repository.*;
import fr.formation.musicstore.service.CommandeService;
import fr.formation.musicstore.service.PanierService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Profile("!test & !restart-check")
@ConditionalOnProperty(name = "musicstore.demo.enabled", havingValue = "true", matchIfMissing = true)
@RequiredArgsConstructor
public class DemoDataInitializer implements ApplicationRunner {
    private final InitialisationRepository initialisations;
    private final InstrumentRepository instruments;
    private final ClientRepository clients;
    private final PanierService paniers;
    private final CommandeService commandes;

    @Override
    @Transactional
    public void run(ApplicationArguments arguments) {
        if (initialisations.existsById("catalogue-v1")) return;
        var catalogue = new ArrayList<Instrument>();
        for (String product : new String[]{
                "Stratocaster|Fender|GUITARE|1299.00|5", "Telecaster|Fender|GUITARE|1199.00|8",
                "FG800|Yamaha|GUITARE|249.00|15", "P45|Yamaha|PIANO|499.00|3",
                "FP10|Roland|PIANO|599.00|0", "TD07|Roland|BATTERIE|799.00|7",
                "Stage Custom|Yamaha|BATTERIE|999.00|2", "Mediator|Dunlop|ACCESSOIRE|1.50|120",
                "Cordes|Ernie Ball|ACCESSOIRE|8.90|60", "Accordeur|Korg|ACCESSOIRE|19.90|25"}) {
            String[] parts = product.split("\\|");
            catalogue.add(instruments.create(new Instrument(null, parts[0], parts[1],
                    TypeInstrument.valueOf(parts[2]), new BigDecimal(parts[3]), Integer.parseInt(parts[4]),
                    "Catalogue initial")));
        }
        for (int i = 1; i <= 5; i++) {
            String email = "demo" + i + "@musicstore.example";
            var client = clients.findByEmail(email).orElseGet(() -> clients.create(
                    new Client(null, "Demonstration", email.substring(0, 5), email, null)));
            if (i <= 2) {
                var panier = paniers.creer(client.getId());
                paniers.ajouterInstrument(panier.id(), catalogue.get(i - 1).getId(), i);
                commandes.creer(panier.id());
            }
        }
        initialisations.saveAndFlush(new Initialisation("catalogue-v1"));
    }
}
