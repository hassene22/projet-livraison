package dao;

import model.Livraison;
import util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LivraisonDAO {

    // ── Lister toutes les livraisons ─────────────────────────────────────

    public List<Livraison> getAllLivraisons() throws SQLException {
        List<Livraison> list = new ArrayList<>();
        String sql = "SELECT l.id_livraison, l.commande_id, l.statut, l.date_prevue, " +
                     "       co.produit, co.quantite, cl.nom_client, cl.email_client " +
                     "FROM livraison l " +
                     "JOIN commande co ON l.commande_id = co.id_commande " +
                     "JOIN client   cl ON co.id_client  = cl.id_client " +
                     "ORDER BY l.date_prevue ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    // ── Filtrer par statut ───────────────────────────────────────────────

    public List<Livraison> getLivraisonsByStatut(String statut) throws SQLException {
        List<Livraison> list = new ArrayList<>();
        String sql = "SELECT l.id_livraison, l.commande_id, l.statut, l.date_prevue, " +
                     "       co.produit, co.quantite, cl.nom_client, cl.email_client " +
                     "FROM livraison l " +
                     "JOIN commande co ON l.commande_id = co.id_commande " +
                     "JOIN client   cl ON co.id_client  = cl.id_client " +
                     "WHERE l.statut = ? " +
                     "ORDER BY l.date_prevue ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, statut);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    // ── Ajouter une livraison complète ────────────────────────────────────
    /**
     * Insère ou réutilise le client (par email), crée la commande,
     * puis insère la livraison. Tout dans une seule connexion.
     */
    public boolean ajouterLivraison(String nomClient, String emailClient,
                                     String produit, int quantite,
                                     String statut, java.util.Date datePrevue)
            throws SQLException {

        try (Connection conn = DBConnection.getConnection()) {

            // ── Étape 1 : Trouver ou créer le client ──────────────────────
            int clientId = -1;

            String findClientSql = "SELECT id_client FROM client WHERE email_client = ?";
            try (PreparedStatement ps = conn.prepareStatement(findClientSql)) {
                ps.setString(1, emailClient);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        // Client existant → on réutilise son ID
                        clientId = rs.getInt("id_client");
                    }
                }
            }

            if (clientId == -1) {
                // Client inexistant → on le crée
                String insertClientSql = "INSERT INTO client (nom_client, email_client) VALUES (?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(
                        insertClientSql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, nomClient);
                    ps.setString(2, emailClient);
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) {
                            clientId = keys.getInt(1);
                        } else {
                            throw new SQLException("Échec de la création du client.");
                        }
                    }
                }
            }

            // ── Étape 2 : Créer la commande ───────────────────────────────
            int commandeId = -1;
            String insertCommandeSql = "INSERT INTO commande (produit, quantite, id_client) VALUES (?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(
                    insertCommandeSql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, produit);
                ps.setInt(2, quantite);
                ps.setInt(3, clientId);
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        commandeId = keys.getInt(1);
                    } else {
                        throw new SQLException("Échec de la création de la commande.");
                    }
                }
            }

            // ── Étape 3 : Créer la livraison ──────────────────────────────
            String insertLivraisonSql =
                    "INSERT INTO livraison (commande_id, statut, date_prevue) VALUES (?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(insertLivraisonSql)) {
                ps.setInt(1, commandeId);
                ps.setString(2, statut);
                ps.setDate(3, new java.sql.Date(datePrevue.getTime()));
                return ps.executeUpdate() > 0;
            }
        }
    }

    // ── Mapper un ResultSet en objet Livraison ────────────────────────────

    private Livraison mapRow(ResultSet rs) throws SQLException {
        Livraison l = new Livraison();
        l.setIdLivraison(rs.getInt("id_livraison"));
        l.setCommandeId(rs.getInt("commande_id"));
        l.setStatut(rs.getString("statut"));
        l.setDatePrevue(rs.getDate("date_prevue"));
        l.setProduit(rs.getString("produit"));
        l.setQuantite(rs.getInt("quantite"));
        l.setNomClient(rs.getString("nom_client"));
        l.setEmailClient(rs.getString("email_client"));
        return l;
    }
}
