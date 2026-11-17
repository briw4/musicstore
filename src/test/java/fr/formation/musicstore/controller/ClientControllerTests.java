package fr.formation.musicstore.controller;

import fr.formation.musicstore.repository.ClientRepository;
import fr.formation.musicstore.repository.SpringDataClientRepository;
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
import static org.hamcrest.Matchers.hasItem;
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
class ClientControllerTests {

    private static final String API = "/api/clients";
    private static final String VALID_CLIENT = """
            {
              "id": 999,
              "nom": "Dupont",
              "prenom": "Jean",
              "email": "jean.dupont@example.com",
              "telephone": "0601020304"
            }
            """;

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ClientRepository repository;
    @Autowired
    private SpringDataClientRepository records;

    @BeforeEach
    void clearClients() {
        records.deleteAll();
    }

    @Test
    void createReadAndUpdateAClient() throws Exception {
        String location = mvc.perform(post(API).contentType(MediaType.APPLICATION_JSON).content(VALID_CLIENT))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.nom").value("Dupont"))
                .andExpect(jsonPath("$.prenom").value("Jean"))
                .andExpect(jsonPath("$.email").value("jean.dupont@example.com"))
                .andExpect(jsonPath("$.telephone").value("0601020304"))
                .andReturn().getResponse().getHeader("Location");

        assertThat(location).startsWith("http://localhost/api/clients/");
        int id = Integer.parseInt(location.substring(location.lastIndexOf('/') + 1));
        assertThat(id).isNotEqualTo(999);

        mvc.perform(get(location))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.nom").value("Dupont"));
        mvc.perform(get(API))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].id", hasItem(id)));

        String updated = VALID_CLIENT.replace("0601020304", "0700000000");
        mvc.perform(put(location).contentType(MediaType.APPLICATION_JSON).content(updated))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.telephone").value("0700000000"));
        mvc.perform(get(location))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.telephone").value("0700000000"));
    }

    @Test
    void missingClientReturnsAProblemDetail() throws Exception {
        String missing = API + "/9223372036854775807";

        mvc.perform(get(missing))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value("Client introuvable : 9223372036854775807"));
        mvc.perform(put(missing).contentType(MediaType.APPLICATION_JSON).content(VALID_CLIENT))
                .andExpect(status().isNotFound());
    }

    @Test
    void missingRequiredFieldsReturnsFieldErrorsWithoutSaving() throws Exception {
        int count = repository.findAll().size();

        mvc.perform(post(API).contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors.nom").exists())
                .andExpect(jsonPath("$.errors.prenom").exists())
                .andExpect(jsonPath("$.errors.email").exists());
        assertThat(repository.findAll()).hasSize(count);
    }

    @Test
    void invalidEmailIsRejected() throws Exception {
        int count = repository.findAll().size();

        mvc.perform(post(API).contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_CLIENT.replace("jean.dupont@example.com", "invalide")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.email").exists());
        assertThat(repository.findAll()).hasSize(count);
    }

    @Test
    void lookupIgnoresCaseAndReturnsTheNormalizedAddress() throws Exception {
        String location = creerClient(VALID_CLIENT.replace("jean.dupont@example.com", "JEAN.DUPONT@EXAMPLE.COM"));
        int id = Integer.parseInt(location.substring(location.lastIndexOf('/') + 1));

        mvc.perform(get(API + "/recherche").param("email", "JEAN.DUPONT@EXAMPLE.COM"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.email").value("jean.dupont@example.com"));
        mvc.perform(get(API + "/recherche").param("email", "missing@example.com"))
                .andExpect(status().isNotFound());
    }

    @Test
    void duplicateCreationReturnsConflictWithoutAddingAClient() throws Exception {
        creerClient(VALID_CLIENT);

        mvc.perform(post(API).contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_CLIENT.replace("jean.dupont@example.com", "JEAN.DUPONT@EXAMPLE.COM")))
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(409));
        assertThat(repository.findAll()).hasSize(1);
    }

    @Test
    void duplicateUpdatePreservesTheClientAndItsOwnAddressRemainsAllowed() throws Exception {
        String first = creerClient(VALID_CLIENT);
        String second = creerClient(VALID_CLIENT.replace("jean.dupont@example.com", "second@example.com"));

        mvc.perform(put(second).contentType(MediaType.APPLICATION_JSON).content(VALID_CLIENT.replace("Dupont", "Wrong")))
                .andExpect(status().isConflict());
        mvc.perform(get(second)).andExpect(status().isOk())
                .andExpect(jsonPath("$.nom").value("Dupont"))
                .andExpect(jsonPath("$.email").value("second@example.com"));
        mvc.perform(put(first).contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_CLIENT.replace("jean.dupont@example.com", "JEAN.DUPONT@EXAMPLE.COM")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("jean.dupont@example.com"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "invalid", "a@"})
    void invalidLookupAddressesReturnBadRequest(String email) throws Exception {
        mvc.perform(get(API + "/recherche").param("email", email)).andExpect(status().isBadRequest());
    }

    @Test
    void lookupRequiresAnEmailParameter() throws Exception {
        mvc.perform(get(API + "/recherche")).andExpect(status().isBadRequest());
    }

    @ParameterizedTest
    @ValueSource(strings = {"nom", "prenom", "email", "telephone"})
    void oversizedFieldsAreRejectedBeforeWritingToTheDatabase(String field) throws Exception {
        String body = VALID_CLIENT.replaceAll("\"" + field + "\": \"[^\"]*\"",
                "\"" + field + "\": \"" + "a".repeat(256) + "\"");

        mvc.perform(post(API).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors." + field).exists());
        assertThat(repository.findAll()).isEmpty();
    }

    @Test
    void changedEmailRemainsSearchableAndTheOldAddressIsRemoved() throws Exception {
        String location = creerClient(VALID_CLIENT);
        String updated = VALID_CLIENT.replace("jean.dupont@example.com", "new@example.com");
        mvc.perform(put(location).contentType(MediaType.APPLICATION_JSON).content(updated))
                .andExpect(status().isOk());

        mvc.perform(get(API + "/recherche").param("email", "jean.dupont@example.com"))
                .andExpect(status().isNotFound());
        mvc.perform(get(API + "/recherche").param("email", "NEW@EXAMPLE.COM"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.email").value("new@example.com"));
    }

    private String creerClient(String body) throws Exception {
        return mvc.perform(post(API).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated()).andReturn().getResponse().getHeader("Location");
    }
}
