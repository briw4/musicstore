package fr.formation.musicstore.controller;

import fr.formation.musicstore.dto.ClientDTO;
import fr.formation.musicstore.service.ClientService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.context.annotation.Import;
import fr.formation.musicstore.config.JwtConfiguration;
import fr.formation.musicstore.config.SecurityConfiguration;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ClientController.class)
@Import({JwtConfiguration.class, SecurityConfiguration.class})
@WithMockUser(roles = "ADMIN")
@ActiveProfiles("test")
class ClientDatabaseConflictControllerTests {

    @Autowired
    private MockMvc mvc;
    @MockitoBean
    private ClientService service;

    @Test
    void databaseConstraintConflictsReturnASafeProblemDetail() throws Exception {
        when(service.creer(any(ClientDTO.class))).thenThrow(new DataIntegrityViolationException("Internal SQL details"));

        mvc.perform(post("/api/clients").contentType(MediaType.APPLICATION_JSON).content("""
                        {"nom":"Dupont", "prenom":"Jean", "email":"jean@example.com"}
                        """))
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.title").value("Conflit de donnees"))
                .andExpect(jsonPath("$.detail").value("Les donnees entrent en conflit avec une contrainte de la base."));
    }
}
