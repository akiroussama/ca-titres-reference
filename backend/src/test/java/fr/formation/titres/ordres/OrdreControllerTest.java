package fr.formation.titres.ordres;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(OrdreController.class)
class OrdreControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private OrdreService service;

    @Test
    @DisplayName("POST /api/ordres crée l'ordre et retourne 201 + statut RECU")
    void post_creer_retourne201() throws Exception {
        OrdreBourse cree = new OrdreBourse("C1", 10, new BigDecimal("42.50"));
        cree.setStatut(StatutOrdre.RECU);
        cree.setFraisPercus(BigDecimal.ZERO);
        when(service.creer(any(OrdreBourse.class))).thenReturn(cree);

        mvc.perform(post("/api/ordres")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"codeClient\":\"C1\",\"quantite\":10,\"coursLimite\":42.50}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.statut").value("RECU"));
    }
}
