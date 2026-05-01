package bean;

import dao.LivraisonDAO;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;
import jakarta.enterprise.context.RequestScoped;
import java.io.Serializable;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

@Named("livraisonBean")
@RequestScoped
public class LivraisonBean implements Serializable {

    private static final long serialVersionUID = 1L;

    // ── Champs du formulaire ─────────────────────────────────────────────
    private String nomClient;       // nouveau
    private String emailClient;
    private String produit;         // nouveau
    private int    quantite = 1;    // nouveau
    private String statut;
    private Date   datePrevue;

    private final LivraisonDAO livraisonDAO = new LivraisonDAO();

    public List<String> getStatuts() {
        return Arrays.asList("EN_PREPARATION", "EN_ROUTE", "LIVREE");
    }

    // ── Action JSF ───────────────────────────────────────────────────────
    public String ajouterLivraison() {
        FacesContext ctx = FacesContext.getCurrentInstance();
        boolean valid = true;

        // 1. Nom client
        if (nomClient == null || nomClient.trim().isEmpty()) {
            ctx.addMessage("form:nomClient",
                    new FacesMessage(FacesMessage.SEVERITY_ERROR,
                            "Erreur", "Le nom du client est obligatoire."));
            valid = false;
        }

        // 2. Email
        if (emailClient == null || emailClient.trim().isEmpty()) {
            ctx.addMessage("form:emailClient",
                    new FacesMessage(FacesMessage.SEVERITY_ERROR,
                            "Erreur", "L'email client est obligatoire."));
            valid = false;
        } else if (!emailClient.matches("^[\\w._%+\\-]+@[\\w.\\-]+\\.[a-zA-Z]{2,}$")) {
            ctx.addMessage("form:emailClient",
                    new FacesMessage(FacesMessage.SEVERITY_ERROR,
                            "Erreur", "Adresse email invalide."));
            valid = false;
        }

        // 3. Produit
        if (produit == null || produit.trim().isEmpty()) {
            ctx.addMessage("form:produit",
                    new FacesMessage(FacesMessage.SEVERITY_ERROR,
                            "Erreur", "Le produit est obligatoire."));
            valid = false;
        }

        // 4. Quantité
        if (quantite <= 0) {
            ctx.addMessage("form:quantite",
                    new FacesMessage(FacesMessage.SEVERITY_ERROR,
                            "Erreur", "La quantité doit être un entier positif."));
            valid = false;
        }

        // 5. Statut
        if (statut == null || statut.trim().isEmpty()) {
            ctx.addMessage("form:statut",
                    new FacesMessage(FacesMessage.SEVERITY_ERROR,
                            "Erreur", "Le statut est obligatoire."));
            valid = false;
        }

        // 6. Date prévue
        if (datePrevue == null) {
            ctx.addMessage("form:datePrevue",
                    new FacesMessage(FacesMessage.SEVERITY_ERROR,
                            "Erreur", "La date prévue est obligatoire."));
            valid = false;
        }

        if (!valid) return null;

        try {
            boolean ok = livraisonDAO.ajouterLivraison(
                    nomClient.trim(), emailClient.trim(),
                    produit.trim(), quantite,
                    statut, datePrevue);

            if (ok) {
                ctx.addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_INFO,
                                "Succès", "Livraison ajoutée avec succès !"));
                return "success";
            } else {
                ctx.addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR,
                                "Erreur", "L'insertion a échoué (0 lignes affectées)."));
                return null;
            }
        } catch (SQLException e) {
            ctx.addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR,
                            "Erreur base de données", e.getMessage()));
            return null;
        } catch (Exception e) {
            ctx.addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR,
                            "Erreur inattendue", e.getClass().getName() + ": " + e.getMessage()));
            return null;
        }
    }

    // ── Getters & Setters ────────────────────────────────────────────────
    public String getNomClient()            { return nomClient; }
    public void setNomClient(String v)      { this.nomClient = v; }

    public String getEmailClient()          { return emailClient; }
    public void setEmailClient(String v)    { this.emailClient = v; }

    public String getProduit()              { return produit; }
    public void setProduit(String v)        { this.produit = v; }

    public int getQuantite()                { return quantite; }
    public void setQuantite(int v)          { this.quantite = v; }

    public String getStatut()               { return statut; }
    public void setStatut(String v)         { this.statut = v; }

    public Date getDatePrevue()             { return datePrevue; }
    public void setDatePrevue(Date v)       { this.datePrevue = v; }
}
