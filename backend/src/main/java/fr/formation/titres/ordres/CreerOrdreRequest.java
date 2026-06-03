package fr.formation.titres.ordres;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

/**
 * DTO d'entrée pour créer un ordre (on n'expose pas l'entité JPA au web).
 */
public record CreerOrdreRequest(
        @NotBlank String codeClient,
        @Positive int quantite,
        @Positive BigDecimal coursLimite) {
}
