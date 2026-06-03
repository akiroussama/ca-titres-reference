package fr.formation.titres.ordres;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Levée quand un ordre n'existe pas — au lieu d'un {@code NoSuchElementException}
 * opaque renvoyé par un accès direct à l'Optional. Convention : {@code orElseThrow}.
 */
@ResponseStatus(HttpStatus.NOT_FOUND)
public class OrdreIntrouvableException extends RuntimeException {

    public OrdreIntrouvableException(Long id) {
        super("Ordre introuvable : " + id);
    }
}
