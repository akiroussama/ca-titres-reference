package fr.formation.titres.ordres;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Service des ordres de bourse. Injection par constructeur ; montants en BigDecimal ;
 * seuils/taux en constantes nommées (pas de nombres magiques).
 */
@Service
public class OrdreService {

    // Frais de courtage par palier (sur le montant brut = cours x quantite).
    static final BigDecimal SEUIL_FORFAIT = new BigDecimal("1000");
    static final BigDecimal SEUIL_PALIER_HAUT = new BigDecimal("10000");
    static final BigDecimal FRAIS_FORFAIT = new BigDecimal("5.00");
    static final BigDecimal TAUX_INTERMEDIAIRE = new BigDecimal("0.015"); // 1,5 %
    static final BigDecimal TAUX_HAUT = new BigDecimal("0.012");          // 1,2 %

    // Agios sur le délai depuis la création.
    static final int SEUIL_AGIOS_JOURS = 30;
    static final BigDecimal TAUX_AGIOS_ANNUEL = new BigDecimal("0.04");
    static final BigDecimal JOURS_ANNEE = new BigDecimal("365");

    private final OrdreRepository repository;

    public OrdreService(OrdreRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public OrdreBourse creer(OrdreBourse ordre) {
        ordre.setStatut(StatutOrdre.RECU);
        ordre.setFraisPercus(BigDecimal.ZERO);
        ordre.setAgiosPercus(BigDecimal.ZERO);
        ordre.setDateCreation(LocalDateTime.now());
        return repository.save(ordre);
    }

    public List<OrdreBourse> listerParClient(String codeClient) {
        return repository.findByCodeClient(codeClient);
    }

    /**
     * Exécute un ordre : calcule frais de courtage + agios éventuels et passe à EXECUTE.
     * Idempotent : un ordre déjà EXECUTE n'est pas recalculé.
     */
    @Transactional
    public OrdreBourse executerOrdre(Long id) {
        OrdreBourse ordre = repository.findById(id)
                .orElseThrow(() -> new OrdreIntrouvableException(id));

        if (ordre.getStatut() == StatutOrdre.BLOQUE) {
            throw new IllegalStateException("Ordre bloqué, exécution impossible : " + id);
        }
        if (ordre.getStatut() == StatutOrdre.EXECUTE) {
            return ordre; // idempotent : frais/agios conservés
        }

        BigDecimal montantBrut = ordre.getCoursLimite().multiply(new BigDecimal(ordre.getQuantite()));
        long jours = ChronoUnit.DAYS.between(ordre.getDateCreation(), LocalDateTime.now());

        ordre.setStatut(StatutOrdre.EXECUTE);
        ordre.setFraisPercus(calculerFrais(montantBrut));
        ordre.setAgiosPercus(calculerAgios(montantBrut, jours));
        ordre.setDateExecution(LocalDateTime.now());
        return repository.save(ordre);
    }

    /** Frais de courtage par palier — pur et déterministe (donc unitairement testable). */
    static BigDecimal calculerFrais(BigDecimal montantBrut) {
        BigDecimal frais;
        if (montantBrut.compareTo(SEUIL_FORFAIT) < 0) {
            frais = FRAIS_FORFAIT;
        } else if (montantBrut.compareTo(SEUIL_PALIER_HAUT) < 0) {
            frais = montantBrut.multiply(TAUX_INTERMEDIAIRE);
        } else {
            frais = montantBrut.multiply(TAUX_HAUT);
        }
        return frais.setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Agios sur le délai. On prend les jours en paramètre (et non l'horloge ici) : la
     * source de temps reste à la périphérie, le calcul est pur, déterministe, testable.
     */
    static BigDecimal calculerAgios(BigDecimal montantBrut, long jours) {
        if (jours <= SEUIL_AGIOS_JOURS) {
            return BigDecimal.ZERO.setScale(2);
        }
        return montantBrut.multiply(TAUX_AGIOS_ANNUEL)
                .multiply(new BigDecimal(jours))
                .divide(JOURS_ANNEE, 2, RoundingMode.HALF_UP);
    }
}
