package fr.formation.musicstore.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:site-${random.uuid};DB_CLOSE_DELAY=-1")
@ActiveProfiles("test")
@AutoConfigureMockMvc
class SiteRoutesTests {
    @Autowired private MockMvc mvc;

    @Test
    void siteRoutesReturnTheAngularAppWithoutAuthentication() throws Exception {
        for (String route : new String[]{"/catalogue", "/instruments/5", "/commandes/12"}) {
            mvc.perform(get(route)).andExpect(status().isOk())
                    .andExpect(content().string(containsString("site-test")));
        }
    }

    @Test
    void indexFileIsServedDirectly() throws Exception {
        mvc.perform(get("/index.html")).andExpect(status().isOk())
                .andExpect(content().string(containsString("site-test")));
    }

    @Test
    void missingFilesStayNotFound() throws Exception {
        mvc.perform(get("/images/introuvable.png")).andExpect(status().isNotFound());
    }

    @Test
    void apiPathsAreNeverReplacedByTheSite() throws Exception {
        mvc.perform(get("/api/inconnu")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/instruments")).andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("application/json"));
    }
}
