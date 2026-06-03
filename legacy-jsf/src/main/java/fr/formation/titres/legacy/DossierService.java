package fr.formation.titres.legacy;

import java.util.Optional;

/**
 * Service legacy (signature historique). La migration le remplacera par un
 * service Spring testé et gaté, côté backend/.
 */
public interface DossierService {

    Optional<Dossier> findById(Long id);
}
