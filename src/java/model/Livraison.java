package model;

import java.io.Serializable;
import java.util.Date;

/**
 * Modèle représentant une livraison (jointure livraison + commande + client).
 */
public class Livraison implements Serializable {

    private static final long serialVersionUID = 1L;

    // Champs livraison
    private int    idLivraison;
    private int    commandeId;
    private String statut;
    private Date   datePrevue;

    // Champs commande (jointure)
    private String produit;
    private int    quantite;

    // Champs client (jointure)
    private String nomClient;
    private String emailClient;

    // ── Constructeurs ────────────────────────────────────────────────────

    public Livraison() {}

    public Livraison(int idLivraison, int commandeId, String statut, Date datePrevue,
                     String produit, int quantite, String nomClient, String emailClient) {
        this.idLivraison  = idLivraison;
        this.commandeId   = commandeId;
        this.statut       = statut;
        this.datePrevue   = datePrevue;
        this.produit      = produit;
        this.quantite     = quantite;
        this.nomClient    = nomClient;
        this.emailClient  = emailClient;
    }

    // ── Getters & Setters ────────────────────────────────────────────────

    public int getIdLivraison()            { return idLivraison; }
    public void setIdLivraison(int v)      { this.idLivraison = v; }

    public int getCommandeId()             { return commandeId; }
    public void setCommandeId(int v)       { this.commandeId = v; }

    public String getStatut()              { return statut; }
    public void setStatut(String v)        { this.statut = v; }

    public Date getDatePrevue()            { return datePrevue; }
    public void setDatePrevue(Date v)      { this.datePrevue = v; }

    public String getProduit()             { return produit; }
    public void setProduit(String v)       { this.produit = v; }

    public int getQuantite()               { return quantite; }
    public void setQuantite(int v)         { this.quantite = v; }

    public String getNomClient()           { return nomClient; }
    public void setNomClient(String v)     { this.nomClient = v; }

    public String getEmailClient()         { return emailClient; }
    public void setEmailClient(String v)   { this.emailClient = v; }

    /**
     * Retourne la classe CSS Bootstrap correspondant au statut.
     */
    public String getBadgeClass() {
        if (statut == null) return "badge bg-secondary";
        switch (statut) {
            case "EN_PREPARATION": return "badge bg-danger";
            case "EN_ROUTE":       return "badge bg-warning text-dark";
            case "LIVREE":         return "badge bg-success";
            default:               return "badge bg-secondary";
        }
    }

    /**
     * Retourne le libellé lisible du statut.
     */
    public String getStatutLabel() {
        if (statut == null) return "Inconnu";
        switch (statut) {
            case "EN_PREPARATION": return "🔴 En préparation";
            case "EN_ROUTE":       return "🟠 En route";
            case "LIVREE":         return "🟢 Livrée";
            default:               return statut;
        }
    }

    @Override
    public String toString() {
        return "Livraison{id=" + idLivraison + ", commande=" + commandeId
               + ", statut=" + statut + ", client=" + nomClient + "}";
    }
}
