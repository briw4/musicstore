package fr.formation.musicstore.controller;

import java.math.BigDecimal;
import fr.formation.musicstore.entity.*;
import fr.formation.musicstore.repository.InstrumentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:catalogue-${random.uuid};DB_CLOSE_DELAY=-1")
@ActiveProfiles("test")
@AutoConfigureMockMvc
@WithMockUser(roles = "ADMIN")
class CatalogueControllerTests {
    @Autowired private MockMvc mvc;
    @Autowired private InstrumentRepository instruments;

    @BeforeEach
    void prepare() {
        instruments.findAll().forEach(item -> instruments.deleteById(item.getId()));
        create("Fender", TypeInstrument.GUITARE, "10.00", 1);
        create("Fender", TypeInstrument.GUITARE, "20.00", 2);
        create("Yamaha", TypeInstrument.PIANO, "30.00", 0);
        create("Fender", TypeInstrument.PIANO, "40.00", 10);
    }

    @Test
    void allCriteriaAreCombinedWithAnd() throws Exception {
        mvc.perform(get("/api/instruments/catalogue").param("marque", " fEnDeR ").param("type", "GUITARE")
                        .param("minimum", "10.00").param("seuil", "5"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.contenu[0].prix").value(20.00));
    }

    @Test
    void descendingSortAndPaginationHaveStableMetadata() throws Exception {
        mvc.perform(get("/api/instruments/catalogue").param("tri", "prix").param("direction", "DESC")
                        .param("taille", "2").param("page", "0"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.totalElements").value(4))
                .andExpect(jsonPath("$.totalPages").value(2)).andExpect(jsonPath("$.contenu[0].prix").value(40.00))
                .andExpect(jsonPath("$.contenu[1].prix").value(30.00));
        mvc.perform(get("/api/instruments/catalogue").param("tri", "prix").param("direction", "DESC")
                        .param("taille", "2").param("page", "1"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.contenu[0].prix").value(20.00));
        mvc.perform(get("/api/instruments/catalogue").param("page", "999"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.contenu").isEmpty());
    }

    @ParameterizedTest
    @CsvSource({"taille,0", "taille,101", "page,-1", "page,1000001", "tri,version",
            "direction,SIDEWAYS", "minimum,-1", "seuil,-1", "type,UNKNOWN"})
    void invalidFiltersAndSortFieldsReturnBadRequest(String parameter, String value) throws Exception {
        mvc.perform(get("/api/instruments/catalogue").param(parameter, value)).andExpect(status().isBadRequest());
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "taille|0|La taille de page doit etre comprise entre 1 et 100",
            "page|-1|Le numero de page doit etre positif ou nul",
            "tri|version|Le tri doit etre id, nom, marque, prix ou quantiteStock",
            "minimum|-1|Le prix minimum doit etre positif ou nul",
            "seuil|-1|Le seuil doit etre positif ou nul"})
    void invalidFiltersReturnFrenchMessages(String parameter, String value, String message) throws Exception {
        mvc.perform(get("/api/instruments/catalogue").param(parameter, value))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors." + parameter).value(message));
    }

    @Test
    void blankBrandsAreNotTreatedAsAnUnfilteredCatalogue() throws Exception {
        mvc.perform(get("/api/instruments/catalogue").param("marque", " ")).andExpect(status().isBadRequest());
    }

    private void create(String marque, TypeInstrument type, String prix, int stock) {
        instruments.create(new Instrument(null, "Produit", marque, type, new BigDecimal(prix), stock, null));
    }
}
