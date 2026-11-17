package fr.formation.musicstore.service;

import java.math.BigDecimal;
import fr.formation.musicstore.entity.*;
import fr.formation.musicstore.mapper.InstrumentMapper;
import fr.formation.musicstore.repository.InMemoryInstrumentRepository;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

class StatistiquesServiceTests {
    private final InMemoryInstrumentRepository repository = new InMemoryInstrumentRepository();
    private final StatistiquesService service = new StatistiquesService(repository, new InstrumentMapper());

    @Test
    void emptyCatalogueHasZeroValuesAndNoMostExpensiveProduct() {
        var stats = service.catalogue();
        assertThat(stats.nombreInstruments()).isZero();
        assertThat(stats.quantiteTotale()).isZero();
        assertThat(stats.valeurStock()).isEqualByComparingTo("0");
        assertThat(stats.prixMoyen()).isEqualByComparingTo("0");
        assertThat(stats.produitLePlusCher()).isNull();
        assertThat(stats.repartitionParMarque()).isEmpty();
        assertThat(stats.valeurParMarque()).isEmpty();
    }

    @Test
    void decimalValuationCountsProductsSeparatelyFromStockUnits() {
        create("Fender", "0.10", 3);
        create("Fender", "2.00", 0);
        var expensive = create("Yamaha", "3.00", 2);

        var stats = service.catalogue();
        assertThat(stats.nombreInstruments()).isEqualTo(3);
        assertThat(stats.quantiteTotale()).isEqualTo(5);
        assertThat(stats.valeurStock()).isEqualByComparingTo("6.30");
        assertThat(stats.prixMoyen()).isEqualByComparingTo("1.70");
        assertThat(stats.produitLePlusCher().id()).isEqualTo(expensive.getId());
        assertThat(stats.repartitionParMarque()).containsEntry("Fender", 2L).containsEntry("Yamaha", 1L);
        assertThat(stats.valeurParMarque().get("Fender")).isEqualByComparingTo("0.30");
        assertThat(stats.ruptures()).isEqualTo(1);
        assertThat(stats.stockFaible()).isEqualTo(3);
    }

    private Instrument create(String marque, String prix, int stock) {
        return repository.create(new Instrument(null, "Produit", marque, TypeInstrument.GUITARE,
                new BigDecimal(prix), stock, null));
    }
}
