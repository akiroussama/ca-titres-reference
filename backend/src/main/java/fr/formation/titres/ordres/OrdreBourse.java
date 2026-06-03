package fr.formation.titres.ordres;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Ordre de bourse (valeurs mobilières).
 * Convention : tout montant est un {@link BigDecimal}, jamais un double/float.
 */
@Entity
public class OrdreBourse {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String codeClient;

    private int quantite;

    private BigDecimal coursLimite;

    @Enumerated(EnumType.STRING)
    private StatutOrdre statut;

    private BigDecimal fraisPercus;

    private BigDecimal agiosPercus;

    private LocalDateTime dateCreation;

    private LocalDateTime dateExecution;

    protected OrdreBourse() {
        // Requis par JPA.
    }

    public OrdreBourse(String codeClient, int quantite, BigDecimal coursLimite) {
        this.codeClient = codeClient;
        this.quantite = quantite;
        this.coursLimite = coursLimite;
    }

    public Long getId() {
        return id;
    }

    public String getCodeClient() {
        return codeClient;
    }

    public int getQuantite() {
        return quantite;
    }

    public BigDecimal getCoursLimite() {
        return coursLimite;
    }

    public StatutOrdre getStatut() {
        return statut;
    }

    public void setStatut(StatutOrdre statut) {
        this.statut = statut;
    }

    public BigDecimal getFraisPercus() {
        return fraisPercus;
    }

    public void setFraisPercus(BigDecimal fraisPercus) {
        this.fraisPercus = fraisPercus;
    }

    public BigDecimal getAgiosPercus() {
        return agiosPercus;
    }

    public void setAgiosPercus(BigDecimal agiosPercus) {
        this.agiosPercus = agiosPercus;
    }

    public LocalDateTime getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(LocalDateTime dateCreation) {
        this.dateCreation = dateCreation;
    }

    public LocalDateTime getDateExecution() {
        return dateExecution;
    }

    public void setDateExecution(LocalDateTime dateExecution) {
        this.dateExecution = dateExecution;
    }
}
