package fr.formation.titres.ordres;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Accès aux ordres. Requêtes dérivées (pas de findAll + filtre mémoire).
 */
public interface OrdreRepository extends JpaRepository<OrdreBourse, Long> {

    List<OrdreBourse> findByCodeClient(String codeClient);
}
