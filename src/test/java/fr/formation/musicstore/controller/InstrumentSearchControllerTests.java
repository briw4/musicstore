package fr.formation.musicstore.controller;

import java.math.BigDecimal;

import fr.formation.musicstore.entity.Instrument;
import fr.formation.musicstore.entity.TypeInstrument;
import fr.formation.musicstore.repository.InstrumentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:musicstore-test-${random.uuid};DB_CLOSE_DELAY=-1")
@ActiveProfiles("test")
@AutoConfigureMockMvc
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

    private Long create(String nom, String marque, TypeInstrument type, String prix, int stock) {
        return repository.create(new Instrument(null, nom, marque, type,
                new BigDecimal(prix), stock, "Description " + nom)).getId();
    }
}
