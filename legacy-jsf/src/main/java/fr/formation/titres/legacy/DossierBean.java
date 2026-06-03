package fr.formation.titres.legacy;

import javax.ejb.EJB;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;
import java.util.logging.Logger;

/**
 * Bean JSF historique (javax.faces) — UI et métier mélangés, dettes assumées.
 * ⚠ Ne PAS prendre pour modèle : voir AGENTS.md pour la route pavée.
 *
 * Chaque dette ci-dessous a son pendant « propre » côté backend/ ; elles
 * sont ici à dessein, hors du scope des garde-fous (cf. README de ce dossier).
 */
@ManagedBean
@ViewScoped
public class DossierBean {

    private static final Logger LOG = Logger.getLogger(DossierBean.class.getName());

    // Dette : injection par champ (la route pavée = injection par constructeur).
    @EJB
    private DossierService service;

    private Long dossierId;

    // Dette : argent en double (la route pavée = BigDecimal).
    private double solde;

    private Dossier dossier;

    public void charger() {
        // Dette : accès direct à l'Optional (la route pavée = orElseThrow).
        this.dossier = service.findById(dossierId).get();
        this.solde = dossier.getSolde();
        // Dette : IBAN journalisé en clair (donnée sensible).
        LOG.info("Chargement du dossier, IBAN = " + dossier.getIban());
    }

    public double getSolde() {
        return solde;
    }

    public Dossier getDossier() {
        return dossier;
    }

    public Long getDossierId() {
        return dossierId;
    }

    public void setDossierId(Long dossierId) {
        this.dossierId = dossierId;
    }
}
