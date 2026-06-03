package fr.formation.titres.legacy;

/**
 * Entité legacy (POJO) — telle que l'existant : argent en double.
 * ⚠ Ne PAS reproduire dans backend/ : la route pavée veut du BigDecimal.
 */
public class Dossier {

    private Long id;
    private String iban;
    private double solde; // dette assumée : un montant ne doit pas être un double

    public Long getId() {
        return id;
    }

    public String getIban() {
        return iban;
    }

    public double getSolde() {
        return solde;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setIban(String iban) {
        this.iban = iban;
    }

    public void setSolde(double solde) {
        this.solde = solde;
    }
}
