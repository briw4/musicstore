package fr.formation.musicstore.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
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
}
