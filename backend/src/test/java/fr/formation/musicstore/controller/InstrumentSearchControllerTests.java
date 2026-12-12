package fr.formation.musicstore.controller;

import java.math.BigDecimal;

import fr.formation.musicstore.entity.Instrument;
import fr.formation.musicstore.entity.TypeInstrument;
import fr.formation.musicstore.repository.InstrumentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.test.context.support.WithMockUser;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:musicstore-test-${random.uuid};DB_CLOSE_DELAY=-1")
@ActiveProfiles("test")
@AutoConfigureMockMvc
@WithMockUser(roles = "ADMIN")
class InstrumentSearchControllerTests {

    private static final String API = "/api/instruments/recherche";

    @Autowired
    private MockMvc mvc;
    @Autowired
    private InstrumentRepository repository;
    private Long firstId;
    private Long boundaryId;
    private Long pianoId;

    @BeforeEach
    void createCatalog() {
        repository.findAll().forEach(instrument -> repository.deleteById(instrument.getId()));
        firstId = create("Stratocaster", "Fender", TypeInstrument.GUITARE, "1299.00", 4);
        boundaryId = create("Telecaster", "Fender", TypeInstrument.GUITARE, "1000.00", 5);
        pianoId = create("Piano", "Yamaha", TypeInstrument.PIANO, "1500.00", 0);
        create("Batterie", "Roland", TypeInstrument.BATTERIE, "500.00", 10);
    }

    @Test
    void brandSearchReturnsOrderedInstrumentDtos() throws Exception {
        mvc.perform(get(API + "/marque").param("marque", " fEnDeR "))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(firstId.intValue()))
                .andExpect(jsonPath("$[1].id").value(boundaryId.intValue()))
                .andExpect(jsonPath("$[0].nom").value("Stratocaster"))
                .andExpect(jsonPath("$[0].marque").value("Fender"))
                .andExpect(jsonPath("$[0].type").value("GUITARE"))
                .andExpect(jsonPath("$[0].prix").value(1299.00))
                .andExpect(jsonPath("$[0].quantiteStock").value(4))
                .andExpect(jsonPath("$[0].description").value("Description Stratocaster"));
    }

    @ParameterizedTest
    @CsvSource({"GUITARE,2", "PIANO,1", "BATTERIE,1"})
    void typeSearchReturnsOnlyTheRequestedType(String type, int count) throws Exception {
        mvc.perform(get(API + "/type").param("type", type)).andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(count))
                .andExpect(jsonPath("$[0].type").value(type));
    }

    @Test
    void priceSearchExcludesTheExactThreshold() throws Exception {
        mvc.perform(get(API + "/prix").param("minimum", "1000.00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(firstId.intValue()))
                .andExpect(jsonPath("$[1].id").value(pianoId.intValue()));
    }

    @Test
    void stockSearchExcludesTheExactThresholdAndIncludesZeroStock() throws Exception {
        mvc.perform(get(API + "/stock").param("seuil", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(firstId.intValue()))
                .andExpect(jsonPath("$[1].id").value(pianoId.intValue()))
                .andExpect(jsonPath("$[1].quantiteStock").value(0));
    }

    @ParameterizedTest
    @CsvSource({"marque,marque,Unknown", "type,type,ACCESSOIRE", "prix,minimum,1500", "stock,seuil,0"})
    void searchesWithoutMatchesReturnEmptyArrays(String route, String parameter, String value) throws Exception {
        mvc.perform(get(API + "/" + route).param(parameter, value))
                .andExpect(status().isOk()).andExpect(content().json("[]"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"marque", "type", "prix", "stock"})
    void eachSearchRequiresItsParameter(String route) throws Exception {
        mvc.perform(get(API + "/" + route)).andExpect(status().isBadRequest());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "\t"})
    void blankBrandsAreRejected(String marque) throws Exception {
        mvc.perform(get(API + "/marque").param("marque", marque)).andExpect(status().isBadRequest());
    }

    @Test
    void oversizedBrandsAreRejected() throws Exception {
        mvc.perform(get(API + "/marque").param("marque", "a".repeat(256))).andExpect(status().isBadRequest());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "UNKNOWN", "guitare", "1"})
    void invalidTypesAreRejected(String type) throws Exception {
        mvc.perform(get(API + "/type").param("type", type)).andExpect(status().isBadRequest());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "-0.01", "abc", "NaN", "1000.001", "10000000000.00"})
    void invalidPriceThresholdsAreRejected(String minimum) throws Exception {
        mvc.perform(get(API + "/prix").param("minimum", minimum)).andExpect(status().isBadRequest());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "-1", "1.5", "2147483648", "abc"})
    void invalidStockThresholdsAreRejected(String seuil) throws Exception {
        mvc.perform(get(API + "/stock").param("seuil", seuil)).andExpect(status().isBadRequest());
    }

    private Long create(String nom, String marque, TypeInstrument type, String prix, int stock) {
        return repository.create(new Instrument(null, nom, marque, type,
                new BigDecimal(prix), stock, "Description " + nom)).getId();
    }
}
