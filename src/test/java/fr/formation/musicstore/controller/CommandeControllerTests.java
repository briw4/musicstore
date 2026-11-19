package fr.formation.musicstore.controller;

import java.math.BigDecimal;
import fr.formation.musicstore.entity.*;
import fr.formation.musicstore.repository.*;
import fr.formation.musicstore.service.PanierService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:orders-api-${random.uuid};DB_CLOSE_DELAY=-1")
@ActiveProfiles("test")
@AutoConfigureMockMvc
@WithMockUser(roles = "ADMIN")
class CommandeControllerTests {
    @Autowired private MockMvc mvc;
    @Autowired private PanierService paniers;
    @Autowired private ClientRepository clients;
    @Autowired private SpringDataClientRepository clientRows;
    @Autowired private InstrumentRepository instruments;
    @Autowired private CommandeRepository commandes;
    private Long clientId;
    private Long cartId;
    private Long instrumentId;

    @BeforeEach
    void prepare() {
        commandes.deleteAll();
        clientRows.deleteAll();
        instruments.findAll().forEach(item -> instruments.deleteById(item.getId()));
        clientId = clients.create(new Client(null, "Nom", "Prenom", "api@example.com", null)).getId();
        instrumentId = instruments.create(new Instrument(null, "Guitare", "Fender", TypeInstrument.GUITARE,
                new BigDecimal("10.10"), 3, null)).getId();
        cartId = paniers.creer(clientId).id();
    }

    @Test
    void checkoutHistoryAndDeliveryStatusesAreExposed() throws Exception {
        paniers.ajouterInstrument(cartId, instrumentId, 1);
        String location = mvc.perform(post("/api/commandes").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"panierId\":" + cartId + "}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.montant").value(10.10))
                .andExpect(jsonPath("$.statut").value("VALIDEE"))
                .andReturn().getResponse().getHeader("Location");
        mvc.perform(get(location)).andExpect(status().isOk()).andExpect(jsonPath("$.articles.length()").value(1));
        mvc.perform(get("/api/commandes")).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1));
        mvc.perform(get("/api/commandes/client/" + clientId)).andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
        mvc.perform(patch(location + "/statut").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"statut\":\"EXPEDIEE\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.statut").value("EXPEDIEE"));
    }

    @Test
    void emptyMissingAndInvalidOrdersReturnAppropriateErrors() throws Exception {
        mvc.perform(post("/api/commandes").contentType(MediaType.APPLICATION_JSON)
                .content("{\"panierId\":" + cartId + "}")).andExpect(status().isConflict());
        mvc.perform(post("/api/commandes").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/api/commandes/9223372036854775807")).andExpect(status().isNotFound());
    }

    @Test
    void orderValidationErrorsAreReportedInFrench() throws Exception {
        mvc.perform(post("/api/commandes").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.panierId").value("Le panier est obligatoire"));
        mvc.perform(post("/api/commandes").contentType(MediaType.APPLICATION_JSON).content("{\"panierId\":0}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.panierId").value("L'identifiant du panier doit etre positif"));
        mvc.perform(patch("/api/commandes/1/statut").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.statut").value("Le statut est obligatoire"));
    }
}
