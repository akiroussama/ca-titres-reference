package fr.formation.titres.ordres;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrdreServiceExecuterTest {

    @Mock
    private OrdreRepository repository;

    @InjectMocks
    private OrdreService service;

    private OrdreBourse ordreRecu(int quantite, String cours) {
        OrdreBourse o = new OrdreBourse("C1", quantite, new BigDecimal(cours));
        o.setStatut(StatutOrdre.RECU);
        o.setDateCreation(LocalDateTime.now()); // frais déterministes ; jours = 0 -> agios 0
        return o;
    }

    @Test
    @DisplayName("executerOrdre nominal : EXECUTE, frais du palier, agios 0 (ordre du jour)")
    void executer_nominal() {
        OrdreBourse o = ordreRecu(10, "200"); // brut 2000 -> frais 30.00
        when(repository.findById(1L)).thenReturn(Optional.of(o));
        when(repository.save(any(OrdreBourse.class))).thenAnswer(i -> i.getArgument(0));

        OrdreBourse execute = service.executerOrdre(1L);

        assertThat(execute.getStatut()).isEqualTo(StatutOrdre.EXECUTE);
        assertThat(execute.getFraisPercus()).isEqualByComparingTo("30.00");
        assertThat(execute.getAgiosPercus()).isEqualByComparingTo("0.00");
        assertThat(execute.getDateExecution()).isNotNull();
    }

    @Test
    @DisplayName("executerOrdre sur un ordre BLOQUE lève une exception")
    void executer_bloque_leveException() {
        OrdreBourse o = ordreRecu(10, "200");
        o.setStatut(StatutOrdre.BLOQUE);
        when(repository.findById(1L)).thenReturn(Optional.of(o));

        assertThatThrownBy(() -> service.executerOrdre(1L))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("bloqué");
    }

    @Test
    @DisplayName("executerOrdre est idempotent : un ordre EXECUTE conserve ses frais")
    void executer_idempotent() {
        OrdreBourse o = ordreRecu(10, "200");
        o.setStatut(StatutOrdre.EXECUTE);
        o.setFraisPercus(new BigDecimal("99.99"));
        when(repository.findById(1L)).thenReturn(Optional.of(o));

        OrdreBourse r = service.executerOrdre(1L);

        assertThat(r.getFraisPercus()).isEqualByComparingTo("99.99");
    }

    @Test
    @DisplayName("executerOrdre sur un id inconnu lève OrdreIntrouvableException")
    void executer_idInconnu_leveException() {
        when(repository.findById(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.executerOrdre(404L))
                .isInstanceOf(OrdreIntrouvableException.class)
                .hasMessageContaining("404");
    }
}
