package fr.formation.titres.ordres;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrdreServiceTest {

    @Mock
    private OrdreRepository repository;

    @InjectMocks
    private OrdreService service;

    @Test
    @DisplayName("créer met l'ordre en RECU avec frais et agios à zéro et une date")
    void creer_metEnRecu_avecZeros() {
        OrdreBourse ordre = new OrdreBourse("C1", 10, new BigDecimal("42.50"));
        when(repository.save(any(OrdreBourse.class))).thenAnswer(inv -> inv.getArgument(0));

        OrdreBourse cree = service.creer(ordre);

        assertThat(cree.getStatut()).isEqualTo(StatutOrdre.RECU);
        assertThat(cree.getFraisPercus()).isEqualByComparingTo("0");
        assertThat(cree.getAgiosPercus()).isEqualByComparingTo("0");
        assertThat(cree.getDateCreation()).isNotNull();
    }

    @Test
    @DisplayName("listerParClient délègue au dépôt par code client")
    void listerParClient_delegueAuDepot() {
        OrdreBourse o = new OrdreBourse("C1", 10, new BigDecimal("42.50"));
        when(repository.findByCodeClient("C1")).thenReturn(List.of(o));

        assertThat(service.listerParClient("C1")).containsExactly(o);
    }
}
