package fr.formation.musicstore.controller;

import java.math.BigDecimal;

import fr.formation.musicstore.entity.Client;
import fr.formation.musicstore.entity.Instrument;
import fr.formation.musicstore.entity.TypeInstrument;
import fr.formation.musicstore.repository.ClientRepository;
import fr.formation.musicstore.repository.InstrumentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class PanierControllerTests {

    private static final String API = "/api/paniers";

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
        clientId = clients.create(new Client(null, "Dupont", "Jean", "cart@example.com", null)).getId();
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
