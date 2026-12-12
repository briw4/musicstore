package fr.formation.musicstore.controller;

import java.math.BigDecimal;
import java.util.UUID;

import fr.formation.musicstore.entity.Client;
import fr.formation.musicstore.entity.Instrument;
import fr.formation.musicstore.entity.TypeInstrument;
import fr.formation.musicstore.repository.ClientRepository;
import fr.formation.musicstore.repository.InstrumentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:musicstore-test-${random.uuid};DB_CLOSE_DELAY=-1")
@ActiveProfiles("test")
@AutoConfigureMockMvc
@WithMockUser(roles = "ADMIN")
class PanierControllerTests {

    private static final String API = "/api/paniers";

    @Test
    void quantityReplacementUpdatesTotalsAndStockConflictPreservesTheLine() throws Exception {
        String location = creerPanier();
        mvc.perform(post(location + "/instruments").contentType(MediaType.APPLICATION_JSON).content(ajout(3)))
                .andExpect(status().isOk());
        mvc.perform(put(location + "/instruments/" + instrumentId).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantite\":2}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.articles[0].quantite").value(2))
                .andExpect(jsonPath("$.montantTotal").value(39.80));
        mvc.perform(put(location + "/instruments/" + instrumentId).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantite\":6}"))
                .andExpect(status().isConflict());
        mvc.perform(get(location)).andExpect(jsonPath("$.articles[0].quantite").value(2));
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-1", "null", "1.5", "2147483648"})
    void quantityReplacementValidatesTheRequest(String quantity) throws Exception {
        mvc.perform(put(creerPanier() + "/instruments/" + instrumentId).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantite\":" + quantity + "}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void quantityReplacementDoesNotCreateAnAbsentLine() throws Exception {
        mvc.perform(put(creerPanier() + "/instruments/" + instrumentId).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantite\":1}"))
                .andExpect(status().isNotFound());
    }

    @Autowired
    private MockMvc mvc;
    @Autowired
    private ClientRepository clients;
    @Autowired
    private InstrumentRepository instruments;

    private Long clientId;
    private Long instrumentId;

    @BeforeEach
    void createCatalogFixtures() {
        clientId = clients.create(new Client(null, "Dupont", "Jean",
                "cart-" + UUID.randomUUID() + "@example.com", null)).getId();
        instrumentId = instruments.create(new Instrument(null, "Guitare", "Yamaha", TypeInstrument.GUITARE,
                new BigDecimal("19.90"), 5, null)).getId();
    }

    @Test
    void createAndReadAnEmptyCart() throws Exception {
        String location = creerPanier();

        assertThat(location).startsWith("http://localhost/api/paniers/");
        mvc.perform(get(location)).andExpect(status().isOk())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.clientId").value(clientId.intValue()))
                .andExpect(jsonPath("$.articles").isEmpty())
                .andExpect(jsonPath("$.montantTotal").value(0));
        mvc.perform(get(location + "/total")).andExpect(status().isOk())
                .andExpect(jsonPath("$").value(0));
    }

    @Test
    void addRepeatedInstrumentAndRemoveItsEntireLine() throws Exception {
        String location = creerPanier();
        mvc.perform(post(location + "/instruments").contentType(MediaType.APPLICATION_JSON).content(ajout(2)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.articles[0].instrument.id").value(instrumentId.intValue()))
                .andExpect(jsonPath("$.articles[0].sousTotal").value(39.80));
        mvc.perform(post(location + "/instruments").contentType(MediaType.APPLICATION_JSON).content(ajout(1)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.articles.length()").value(1))
                .andExpect(jsonPath("$.articles[0].quantite").value(3))
                .andExpect(jsonPath("$.montantTotal").value(59.70));
        mvc.perform(get(location + "/total")).andExpect(status().isOk())
                .andExpect(jsonPath("$").value(59.70));
        assertThat(instruments.findById(instrumentId).orElseThrow().getQuantiteStock()).isEqualTo(5);

        mvc.perform(delete(location + "/instruments/" + instrumentId)).andExpect(status().isOk())
                .andExpect(jsonPath("$.articles").isEmpty())
                .andExpect(jsonPath("$.montantTotal").value(0));
        mvc.perform(get(location)).andExpect(status().isOk())
                .andExpect(jsonPath("$.articles").isEmpty());
    }

    @Test
    void stockConflictReturnsAProblemDetailWithoutChangingTheCart() throws Exception {
        String location = creerPanier();
        mvc.perform(post(location + "/instruments").contentType(MediaType.APPLICATION_JSON).content(ajout(3)))
                .andExpect(status().isOk());

        mvc.perform(post(location + "/instruments").contentType(MediaType.APPLICATION_JSON).content(ajout(3)))
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.detail").value("Stock insuffisant pour l'instrument : " + instrumentId));
        mvc.perform(get(location)).andExpect(status().isOk())
                .andExpect(jsonPath("$.articles[0].quantite").value(3))
                .andExpect(jsonPath("$.montantTotal").value(59.70));
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-1", "null", "1.5", "2147483648"})
    void invalidQuantitiesReturnBadRequestWithoutChangingTheCart(String quantite) throws Exception {
        String location = creerPanier();
        String body = ajout(1).replace("\"quantite\":1", "\"quantite\":" + quantite);

        mvc.perform(post(location + "/instruments").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());
        mvc.perform(get(location)).andExpect(status().isOk())
                .andExpect(jsonPath("$.articles").isEmpty())
                .andExpect(jsonPath("$.montantTotal").value(0));
    }

    @Test
    void missingFieldsReturnValidationErrors() throws Exception {
        mvc.perform(post(API).contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.clientId").exists());
        String location = creerPanier();

        mvc.perform(post(location + "/instruments").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.instrumentId").exists())
                .andExpect(jsonPath("$.errors.quantite").exists());
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-1"})
    void nonPositiveClientAndInstrumentIdsAreRejected(String id) throws Exception {
        mvc.perform(post(API).contentType(MediaType.APPLICATION_JSON).content("{\"clientId\":" + id + "}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.clientId").exists());
        String location = creerPanier();
        String body = "{\"instrumentId\":" + id + ",\"quantite\":1}";

        mvc.perform(post(location + "/instruments").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.instrumentId").exists());
    }

    @Test
    void unknownClientsCartsAndInstrumentsReturnNotFound() throws Exception {
        String missing = API + "/9223372036854775807";
        mvc.perform(post(API).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"clientId\":9223372036854775807}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Client introuvable : 9223372036854775807"));
        mvc.perform(get(missing)).andExpect(status().isNotFound());
        mvc.perform(get(missing + "/total")).andExpect(status().isNotFound());
        mvc.perform(post(missing + "/instruments").contentType(MediaType.APPLICATION_JSON).content(ajout(1)))
                .andExpect(status().isNotFound());
        mvc.perform(delete(missing + "/instruments/" + instrumentId)).andExpect(status().isNotFound());

        String location = creerPanier();
        mvc.perform(post(location + "/instruments").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"instrumentId\":9223372036854775807,\"quantite\":1}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Instrument introuvable : 9223372036854775807"));
        mvc.perform(delete(location + "/instruments/" + instrumentId)).andExpect(status().isNotFound());
        mvc.perform(get(location)).andExpect(status().isOk()).andExpect(jsonPath("$.articles").isEmpty());
    }

    @Test
    void malformedJsonAndInvalidPathsReturnBadRequest() throws Exception {
        mvc.perform(post(API).contentType(MediaType.APPLICATION_JSON).content("{invalid"))
                .andExpect(status().isBadRequest());
        mvc.perform(get(API + "/abc")).andExpect(status().isBadRequest());
        String location = creerPanier();
        mvc.perform(post(location + "/instruments").contentType(MediaType.APPLICATION_JSON).content("{invalid"))
                .andExpect(status().isBadRequest());
        mvc.perform(delete(location + "/instruments/abc")).andExpect(status().isBadRequest());
        mvc.perform(get(location)).andExpect(status().isOk()).andExpect(jsonPath("$.articles").isEmpty());
    }

    private String creerPanier() throws Exception {
        return mvc.perform(post(API).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"clientId\":" + clientId + "}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getHeader("Location");
    }

    private String ajout(int quantite) {
        return "{\"instrumentId\":%d,\"quantite\":%d}".formatted(instrumentId, quantite);
    }
}
