package fr.formation.titres.ordres;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Valeurs metier (frais par palier, agios) prouvees au prealable par harnais Java
 * (javac/java) — voir le journal de build. Ces tests figent ces valeurs et leurs bornes.
 */
class OrdreCalculsTest {

    @ParameterizedTest
    @CsvSource({
            "500, 5.00",       // forfait (< 1000)
            "1000, 15.00",     // borne basse : 1,5 %
            "2000, 30.00",     // 1,5 %
            "9999, 149.99",    // 1,5 % arrondi HALF_UP
            "10000, 120.00",   // borne haute : 1,2 %
            "50000, 600.00"    // 1,2 %
    })
    @DisplayName("frais de courtage par palier (bornes incluses)")
    void calculerFrais_parPalier(String brut, String attendu) {
        assertThat(OrdreService.calculerFrais(new BigDecimal(brut)))
                .isEqualByComparingTo(attendu);
    }

    @ParameterizedTest
    @CsvSource({
            "15000, 30, 0.00",   // <= 30 jours : pas d'agios
            "15000, 31, 50.96",  // borne : 31 jours
            "15000, 60, 98.63"   // 60 jours
    })
    @DisplayName("agios selon le délai (borne 30 jours)")
    void calculerAgios_selonDelai(String brut, long jours, String attendu) {
        assertThat(OrdreService.calculerAgios(new BigDecimal(brut), jours))
                .isEqualByComparingTo(attendu);
    }
}
