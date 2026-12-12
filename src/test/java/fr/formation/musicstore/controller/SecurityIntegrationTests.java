package fr.formation.musicstore.controller;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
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
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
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
    @Autowired private JwtEncoder jwtEncoder;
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
    void loginValidationErrorsAreReportedInFrench() throws Exception {
        mvc.perform(post("/api/auth/connexion").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.email").value("L'email est obligatoire"))
                .andExpect(jsonPath("$.errors.password").value("Le mot de passe est obligatoire"));
        mvc.perform(post("/api/auth/connexion").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"invalide\",\"password\":\"" + PASSWORD + "\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.email").value("L'email doit etre valide"));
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
        mvc.perform(put("/api/paniers/" + cartId + "/instruments/" + instrumentId)
                        .header("Authorization", bearer(second)).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantite\":2}"))
                .andExpect(status().isForbidden());
        mvc.perform(put("/api/paniers/" + cartId + "/instruments/" + instrumentId)
                        .header("Authorization", bearer(first)).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantite\":1}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.articles[0].quantite").value(1));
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

    @Test
    void adminTokensAuthorizeManagementWhileClientTokensRemainRestricted() throws Exception {
        mvc.perform(get("/api/statistiques/catalogue").header("Authorization", bearer(first)))
                .andExpect(status().isForbidden());
        var compte = comptes.findByClientEmail("first@example.com").orElseThrow();
        compte.setRole(Role.ADMIN);
        comptes.saveAndFlush(compte);
        String login = mvc.perform(post("/api/auth/connexion").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"first@example.com\",\"password\":\"" + PASSWORD + "\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.role").value("ADMIN"))
                .andReturn().getResponse().getContentAsString();
        String admin = "Bearer " + JsonPath.read(login, "$.accessToken");
        mvc.perform(get("/api/clients").header("Authorization", admin)).andExpect(status().isOk());
        mvc.perform(get("/api/clients/" + second.clientId()).header("Authorization", admin)).andExpect(status().isOk());
        mvc.perform(get("/api/statistiques/catalogue").header("Authorization", admin))
                .andExpect(status().isOk()).andExpect(jsonPath("$.valeurStock").value(30.30));
        mvc.perform(get("/api/commandes").header("Authorization", admin)).andExpect(status().isOk());
        mvc.perform(post("/api/instruments").header("Authorization", bearer(second))
                .contentType(MediaType.APPLICATION_JSON).content("{}" )).andExpect(status().isForbidden());
    }

    @Test
    void invalidExpiredWrongIssuerAndWrongAudienceTokensAreRejected() throws Exception {
        mvc.perform(get("/api/clients").header("Authorization", "Bearer invalid")).andExpect(status().isUnauthorized());
        String[] parts = first.token().split("\\.");
        mvc.perform(get("/api/clients").header("Authorization", "Bearer " + parts[0] + ".e30." + parts[2]))
                .andExpect(status().isUnauthorized());
        for (int scenario = 0; scenario < 3; scenario++) {
            var now = Instant.now();
            var claims = JwtClaimsSet.builder().issuer(scenario == 0 ? "other" : "musicstore")
                    .audience(List.of(scenario == 1 ? "other" : "musicstore-api")).subject("1")
                    .issuedAt(now.minusSeconds(7200)).expiresAt(scenario == 2 ? now.minusSeconds(3600) : now.plusSeconds(600))
                    .claim("roles", List.of("ADMIN")).claim("clientId", first.clientId()).build();
            String token = jwtEncoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims))
                    .getTokenValue();
            mvc.perform(get("/api/clients").header("Authorization", "Bearer " + token)).andExpect(status().isUnauthorized());
        }
    }

    @Test
    void registrationCannotAssignAdminOrCreateDuplicateOrWeakAccounts() throws Exception {
        long count = clients.count();
        String body = "{\"client\":{\"nom\":\"Nom\",\"prenom\":\"Prenom\",\"email\":\"first@example.com\"},"
                + "\"password\":\"" + PASSWORD + "\"}";
        mvc.perform(post("/api/auth/inscription").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isConflict());
        mvc.perform(post("/api/auth/inscription").contentType(MediaType.APPLICATION_JSON)
                        .content(body.replace("first@example.com", "weak@example.com").replace(PASSWORD, "short")))
                .andExpect(status().isBadRequest());
        assertThat(clients.count()).isEqualTo(count);
        String result = mvc.perform(post("/api/auth/inscription").contentType(MediaType.APPLICATION_JSON)
                        .content(body.replace("first@example.com", "intruder@example.com")
                                .replace("\"password\"", "\"role\":\"ADMIN\",\"password\"")))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.role").value("CLIENT"))
                .andReturn().getResponse().getContentAsString();
        mvc.perform(get("/api/statistiques/catalogue").header("Authorization", "Bearer "
                + JsonPath.read(result, "$.accessToken"))).andExpect(status().isForbidden());
    }

    @Test
    void registrationValidationErrorsAreReportedInFrench() throws Exception {
        mvc.perform(post("/api/auth/inscription").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.client").value("Les informations du client sont obligatoires"))
                .andExpect(jsonPath("$.errors.password").value("Le mot de passe est obligatoire"));
        mvc.perform(post("/api/auth/inscription").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"client\":{\"nom\":\"Nom\",\"prenom\":\"Prenom\",\"email\":\"short@example.com\"},"
                                + "\"password\":\"short\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.password").value("Le mot de passe doit contenir entre 12 et 128 caracteres"));
    }

    @Test
    void profileWritesCannotChangeAnotherClientOrEscalateTheAccountRole() throws Exception {
        String body = "{\"nom\":\"Updated\",\"prenom\":\"User\",\"email\":\"new@example.com\",\"role\":\"ADMIN\"}";
        mvc.perform(put("/api/clients/" + second.clientId()).header("Authorization", bearer(first))
                .contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isForbidden());
        mvc.perform(put("/api/clients/" + first.clientId()).header("Authorization", bearer(first))
                .contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isOk());
        mvc.perform(post("/api/auth/connexion").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"new@example.com\",\"password\":\"" + PASSWORD + "\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.role").value("CLIENT"));
        mvc.perform(get("/api/clients/" + second.clientId()).header("Authorization", bearer(second)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.email").value("second@example.com"));
    }

    @Test
    void tokensMustContainAnExpiryAndStructuredRoles() throws Exception {
        for (int scenario = 0; scenario < 3; scenario++) {
            var builder = JwtClaimsSet.builder().issuer("musicstore").audience(List.of("musicstore-api"))
                    .subject("1").issuedAt(Instant.now()).claim("clientId", first.clientId());
            if (scenario != 0) builder.expiresAt(Instant.now().plusSeconds(600));
            if (scenario != 1) builder.claim("roles", scenario == 2 ? "ADMIN" : List.of("ADMIN"));
            String token = jwtEncoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), builder.build()))
                    .getTokenValue();
            mvc.perform(get("/api/clients").header("Authorization", "Bearer " + token)).andExpect(status().isUnauthorized());
        }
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
