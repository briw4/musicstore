package fr.formation.musicstore.controller;

import fr.formation.musicstore.dto.InstrumentDTO;
import fr.formation.musicstore.entity.InstrumentJpaEntity;
import fr.formation.musicstore.service.InstrumentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.context.annotation.Import;
import fr.formation.musicstore.config.JwtConfiguration;
import fr.formation.musicstore.config.SecurityConfiguration;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(InstrumentController.class)
@Import({JwtConfiguration.class, SecurityConfiguration.class})
@WithMockUser(roles = "ADMIN")
@ActiveProfiles("test")
class InstrumentConcurrencyControllerTests {

    @Autowired
    private MockMvc mvc;
    @MockitoBean
    private InstrumentService service;

    @Test
    void staleWritesReturnAConflictProblemDetail() throws Exception {
        when(service.modifier(eq(1L), any(InstrumentDTO.class)))
                .thenThrow(new ObjectOptimisticLockingFailureException(InstrumentJpaEntity.class, 1L));

        mvc.perform(put("/api/instruments/1").contentType(MediaType.APPLICATION_JSON).content("""
                        {"nom":"Guitare", "marque":"Fender", "type":"GUITARE", "prix":1299.00, "quantiteStock":1}
                        """))
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.title").value("Modification concurrente"));
    }
}
