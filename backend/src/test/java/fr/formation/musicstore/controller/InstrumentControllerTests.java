package fr.formation.musicstore.controller;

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
class InstrumentControllerTests {

    private static final String API = "/api/instruments";
    private static final String VALID_INSTRUMENT = """
            {
              "id": 999,
              "nom": "Guitare acoustique",
              "marque": "Yamaha",
              "type": "GUITARE",
              "prix": 199.90,
              "quantiteStock": 3,
              "description": "Guitare pour debutant"
            }
            """;

    @Autowired
    private MockMvc mvc;

    @Autowired
    private InstrumentRepository repository;

    @BeforeEach
    void clearRepository() {
        repository.findAll().forEach(instrument -> repository.deleteById(instrument.getId()));
    }

    @Test
    void createReadUpdateAndDeleteAnInstrument() throws Exception {
        String location = mvc.perform(post(API).contentType(MediaType.APPLICATION_JSON).content(VALID_INSTRUMENT))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.nom").value("Guitare acoustique"))
                .andExpect(jsonPath("$.marque").value("Yamaha"))
                .andExpect(jsonPath("$.type").value("GUITARE"))
                .andExpect(jsonPath("$.prix").value(199.90))
                .andExpect(jsonPath("$.quantiteStock").value(3))
                .andExpect(jsonPath("$.description").value("Guitare pour debutant"))
                .andReturn().getResponse().getHeader("Location");

        assertThat(location).startsWith("http://localhost/api/instruments/");
        int id = Integer.parseInt(location.substring(location.lastIndexOf('/') + 1));
        assertThat(id).isNotEqualTo(999);

        mvc.perform(get(location))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.quantiteStock").value(3));
        mvc.perform(get(API))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(id));

        String updated = VALID_INSTRUMENT.replace("Guitare acoustique", "Guitare classique")
                .replace("199.90", "249.50").replace("\"quantiteStock\": 3", "\"quantiteStock\": 0");
        mvc.perform(put(location).contentType(MediaType.APPLICATION_JSON).content(updated))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.nom").value("Guitare classique"))
                .andExpect(jsonPath("$.prix").value(249.50))
                .andExpect(jsonPath("$.quantiteStock").value(0));
        mvc.perform(get(location))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nom").value("Guitare classique"))
                .andExpect(jsonPath("$.quantiteStock").value(0));

        mvc.perform(delete(location)).andExpect(status().isNoContent()).andExpect(content().string(""));
        mvc.perform(get(location)).andExpect(status().isNotFound());
        mvc.perform(get(API)).andExpect(status().isOk()).andExpect(content().json("[]"));
    }

    @Test
    void emptyCatalogReturnsAnEmptyArray() throws Exception {
        mvc.perform(get(API)).andExpect(status().isOk()).andExpect(content().json("[]"));
    }

    @Test
    void missingInstrumentReturnsAProblemDetailForEveryOperation() throws Exception {
        String missing = API + "/9223372036854775807";

        mvc.perform(get(missing))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value("Instrument introuvable : 9223372036854775807"));
        mvc.perform(put(missing).contentType(MediaType.APPLICATION_JSON).content(VALID_INSTRUMENT))
                .andExpect(status().isNotFound());
        mvc.perform(delete(missing)).andExpect(status().isNotFound());
        assertThat(repository.findAll()).isEmpty();
    }

    @Test
    void missingRequiredFieldsReturnsFieldErrorsWithoutSaving() throws Exception {
        mvc.perform(post(API).contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors.nom").exists())
                .andExpect(jsonPath("$.errors.marque").exists())
                .andExpect(jsonPath("$.errors.type").exists())
                .andExpect(jsonPath("$.errors.prix").exists())
                .andExpect(jsonPath("$.errors.quantiteStock").exists());
        assertThat(repository.findAll()).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(strings = {"nom", "marque"})
    void blankTextFieldsAreRejected(String field) throws Exception {
        String invalid = VALID_INSTRUMENT.replaceAll("\"" + field + "\": \"[^\"]*\"", "\"" + field + "\": \"   \"");

        mvc.perform(post(API).contentType(MediaType.APPLICATION_JSON).content(invalid))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors." + field).exists());
        assertThat(repository.findAll()).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(strings = {"nom", "marque"})
    void oversizedTextFieldsAreRejectedBeforeWritingToTheDatabase(String field) throws Exception {
        String invalid = VALID_INSTRUMENT.replaceAll("\"" + field + "\": \"[^\"]*\"",
                "\"" + field + "\": \"" + "a".repeat(256) + "\"");

        mvc.perform(post(API).contentType(MediaType.APPLICATION_JSON).content(invalid))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors." + field).exists());
        assertThat(repository.findAll()).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(strings = {"-1", "199.999", "10000000000.00"})
    void invalidPricesAreRejected(String price) throws Exception {
        mvc.perform(post(API).contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_INSTRUMENT.replace("199.90", price)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.prix").exists());
        assertThat(repository.findAll()).isEmpty();
    }

    @Test
    void invalidUpdatePreservesTheStoredInstrument() throws Exception {
        String location = mvc.perform(post(API).contentType(MediaType.APPLICATION_JSON).content(VALID_INSTRUMENT))
                .andExpect(status().isCreated()).andReturn().getResponse().getHeader("Location");

        mvc.perform(put(location).contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_INSTRUMENT.replace("\"quantiteStock\": 3", "\"quantiteStock\": -1")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.quantiteStock").exists());
        mvc.perform(get(location)).andExpect(status().isOk()).andExpect(jsonPath("$.quantiteStock").value(3));
    }

    @Test
    void negativeStockIsRejectedOnCreation() throws Exception {
        mvc.perform(post(API).contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_INSTRUMENT.replace("\"quantiteStock\": 3", "\"quantiteStock\": -1")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.quantiteStock").exists());
        assertThat(repository.findAll()).isEmpty();
    }

    @Test
    void unknownTypeIsRejected() throws Exception {
        mvc.perform(post(API).contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_INSTRUMENT.replace("GUITARE", "XYZ")))
                .andExpect(status().isBadRequest());
        assertThat(repository.findAll()).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(strings = {"1.5", "2147483648"})
    void nonIntegerOrOverflowingStockIsRejected(String stock) throws Exception {
        mvc.perform(post(API).contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_INSTRUMENT.replace("\"quantiteStock\": 3", "\"quantiteStock\": " + stock)))
                .andExpect(status().isBadRequest());
        assertThat(repository.findAll()).isEmpty();
    }

    @Test
    void zeroPriceZeroStockAndNoDescriptionAreAccepted() throws Exception {
        String input = """
                {"nom":"Mediator", "marque":"Dunlop", "type":"ACCESSOIRE", "prix":0, "quantiteStock":0}
                """;
        mvc.perform(post(API).contentType(MediaType.APPLICATION_JSON).content(input))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.prix").value(0))
                .andExpect(jsonPath("$.quantiteStock").value(0));
    }

    @Test
    void malformedJsonAndInvalidPathIdsReturnBadRequest() throws Exception {
        mvc.perform(post(API).contentType(MediaType.APPLICATION_JSON).content("{invalid"))
                .andExpect(status().isBadRequest());
        mvc.perform(get(API + "/abc")).andExpect(status().isBadRequest());
        assertThat(repository.findAll()).isEmpty();
    }
}
