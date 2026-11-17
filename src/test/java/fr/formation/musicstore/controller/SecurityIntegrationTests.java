package fr.formation.musicstore.controller;

import java.math.BigDecimal;
import com.jayway.jsonpath.JsonPath;
import fr.formation.musicstore.entity.*;
import fr.formation.musicstore.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {"spring.datasource.url=jdbc:h2:mem:security-${random.uuid};DB_CLOSE_DELAY=-1",
        "musicstore.jwt.secret=test-only-signing-key-with-at-least-thirty-two-bytes"})
@ActiveProfiles("test")
@AutoConfigureMockMvc
class SecurityIntegrationTests {
    private static final String PASSWORD = "Correct-password-123";
    @Autowired private MockMvc mvc;
    @Autowired private CompteRepository comptes;
    @Autowired private CommandeRepository commandes;
    @Autowired private SpringDataClientRepository clients;
    @Autowired private InstrumentRepository instruments;
    @Autowired private PasswordEncoder passwordEncoder;
    private Session first;
    private Session second;
    private Long instrumentId;

    @BeforeEach
    void prepare() throws Exception {
        commandes.deleteAll();
        comptes.deleteAll();
        clients.deleteAll();
        instruments.findAll().forEach(item -> instruments.deleteById(item.getId()));
        var offline = new ClientJpaEntity();
        offline.setNom("Sans compte");
        offline.setPrenom("Client");
        offline.setEmail("offline@example.com");
        clients.saveAndFlush(offline);
        first = inscrire("first@example.com");
        second = inscrire("second@example.com");
        instrumentId = instruments.create(new Instrument(null, "Guitare", "Fender", TypeInstrument.GUITARE,
                new BigDecimal("10.10"), 3, null)).getId();
    }

    @Test
    void visitorsCanReadTheCatalogueButCannotAccessPrivateData() throws Exception {
        mvc.perform(get("/api/instruments")).andExpect(status().isOk());
        mvc.perform(get("/swagger-ui/index.html")).andExpect(status().isOk());
        mvc.perform(get("/api/clients")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/statistiques/catalogue")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/commandes")).andExpect(status().isUnauthorized());
    }

    @Test
    void clientsCanReadTheirProfileButCannotReadAnotherClientOrTheDirectory() throws Exception {
        mvc.perform(get("/api/clients/" + first.clientId()).header("Authorization", bearer(first)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.email").value("first@example.com"));
        mvc.perform(get("/api/clients/" + second.clientId()).header("Authorization", bearer(first)))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/clients").header("Authorization", bearer(first))).andExpect(status().isForbidden());
        mvc.perform(get("/api/clients/recherche").param("email", "second@example.com")
                .header("Authorization", bearer(first))).andExpect(status().isForbidden());
    }

    @Test
    void passwordsAreHashedAndLoginIsCaseInsensitiveAndStateless() throws Exception {
        String hash = comptes.findByClientEmail("first@example.com").orElseThrow().getPasswordHash();
        assertThat(hash).isNotEqualTo(PASSWORD);
        assertThat(passwordEncoder.matches(PASSWORD, hash)).isTrue();
        var response = mvc.perform(post("/api/auth/connexion").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"FIRST@EXAMPLE.COM\",\"password\":\"" + PASSWORD + "\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.expiresIn").value(1800)).andReturn().getResponse();
        assertThat(response.getCookie("JSESSIONID")).isNull();
        mvc.perform(get("/api/clients/" + first.clientId()).header("Authorization", "Bearer "
                + JsonPath.read(response.getContentAsString(), "$.accessToken"))).andExpect(status().isOk());
        for (String email : java.util.List.of("first@example.com", "missing@example.com")) {
            mvc.perform(post("/api/auth/connexion").contentType(MediaType.APPLICATION_JSON)
                            .content("{\"email\":\"" + email + "\",\"password\":\"Wrong-password-123\"}"))
                    .andExpect(status().isUnauthorized()).andExpect(jsonPath("$.detail").value("Identifiants invalides"));
        }
    }

    @Test
    void cartAndOrderOwnershipCannotBeBypassedWithAnotherId() throws Exception {
        String created = mvc.perform(post("/api/paniers").header("Authorization", bearer(first))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"clientId\":" + first.clientId() + "}"))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        Long cartId = ((Number) JsonPath.read(created, "$.id")).longValue();
        mvc.perform(post("/api/paniers").header("Authorization", bearer(second)).contentType(MediaType.APPLICATION_JSON)
                .content("{\"clientId\":" + first.clientId() + "}")).andExpect(status().isForbidden());
        String article = "{\"instrumentId\":" + instrumentId + ",\"quantite\":1}";
        mvc.perform(post("/api/paniers/" + cartId + "/instruments").header("Authorization", bearer(first))
                .contentType(MediaType.APPLICATION_JSON).content(article)).andExpect(status().isOk());
        mvc.perform(get("/api/paniers/" + cartId).header("Authorization", bearer(second))).andExpect(status().isForbidden());
        mvc.perform(delete("/api/paniers/" + cartId + "/instruments/" + instrumentId)
                .header("Authorization", bearer(second))).andExpect(status().isForbidden());
        String checkout = "{\"panierId\":" + cartId + "}";
        mvc.perform(post("/api/commandes").header("Authorization", bearer(second)).contentType(MediaType.APPLICATION_JSON)
                .content(checkout)).andExpect(status().isForbidden());
        String order = mvc.perform(post("/api/commandes").header("Authorization", bearer(first))
                        .contentType(MediaType.APPLICATION_JSON).content(checkout))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        Long orderId = ((Number) JsonPath.read(order, "$.id")).longValue();
        mvc.perform(get("/api/commandes/" + orderId).header("Authorization", bearer(first))).andExpect(status().isOk());
        mvc.perform(get("/api/commandes/" + orderId).header("Authorization", bearer(second))).andExpect(status().isForbidden());
        mvc.perform(get("/api/commandes/client/" + first.clientId()).header("Authorization", bearer(second)))
                .andExpect(status().isForbidden());
        mvc.perform(patch("/api/commandes/" + orderId + "/statut").header("Authorization", bearer(first))
                .contentType(MediaType.APPLICATION_JSON).content("{\"statut\":\"EXPEDIEE\"}")).andExpect(status().isForbidden());
    }

    private Session inscrire(String email) throws Exception {
        String body = "{\"client\":{\"nom\":\"Nom\",\"prenom\":\"Prenom\",\"email\":\"" + email
                + "\"},\"password\":\"" + PASSWORD + "\"}";
        String result = mvc.perform(post("/api/auth/inscription").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.role").value("CLIENT"))
                .andReturn().getResponse().getContentAsString();
        return new Session(JsonPath.read(result, "$.accessToken"), ((Number) JsonPath.read(result, "$.clientId")).longValue());
    }

    private String bearer(Session session) { return "Bearer " + session.token(); }
    private record Session(String token, Long clientId) { }
}
