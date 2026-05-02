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

    // ── Obtenir une livraison par son ID ─────────────────────────────────

    public Livraison getLivraisonById(int idLivraison) throws SQLException {
        String sql = "SELECT l.id_livraison, l.commande_id, l.statut, l.date_prevue, " +
                     "       co.produit, co.quantite, cl.nom_client, cl.email_client " +
                     "FROM livraison l " +
                     "JOIN commande co ON l.commande_id = co.id_commande " +
                     "JOIN client   cl ON co.id_client  = cl.id_client " +
                     "WHERE l.id_livraison = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idLivraison);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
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
            int clientId = findOrCreateClient(conn, nomClient, emailClient);

            // ── Étape 2 : Créer la commande ───────────────────────────────
            int commandeId = createCommande(conn, produit, quantite, clientId);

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

    // ── Modifier une livraison existante ──────────────────────────────────
    /**
     * Met à jour les données client, commande et livraison pour l'ID donné.
     * Le client est identifié par son email ; si l'email a changé, on
     * cherche/crée le nouveau client et on réaffecte la commande.
     */
    public boolean modifierLivraison(int idLivraison,
                                      String nomClient, String emailClient,
                                      String produit, int quantite,
                                      String statut, java.util.Date datePrevue)
            throws SQLException {

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                // ── Récupérer la commande_id liée à la livraison ──────────
                int commandeId = -1;
                String getCommandeSql = "SELECT commande_id FROM livraison WHERE id_livraison = ?";
                try (PreparedStatement ps = conn.prepareStatement(getCommandeSql)) {
                    ps.setInt(1, idLivraison);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            commandeId = rs.getInt("commande_id");
                        } else {
                            throw new SQLException("Livraison introuvable : id=" + idLivraison);
                        }
                    }
                }

                // ── Trouver ou créer le client (par nouvel email) ─────────
                int clientId = findOrCreateClient(conn, nomClient, emailClient);

                // ── Mettre à jour la commande ─────────────────────────────
                String updateCommandeSql =
                        "UPDATE commande SET produit = ?, quantite = ?, id_client = ? " +
                        "WHERE id_commande = ?";
                try (PreparedStatement ps = conn.prepareStatement(updateCommandeSql)) {
                    ps.setString(1, produit);
                    ps.setInt(2, quantite);
                    ps.setInt(3, clientId);
                    ps.setInt(4, commandeId);
                    ps.executeUpdate();
                }

                // ── Mettre à jour la livraison ────────────────────────────
                String updateLivraisonSql =
                        "UPDATE livraison SET statut = ?, date_prevue = ? " +
                        "WHERE id_livraison = ?";
                try (PreparedStatement ps = conn.prepareStatement(updateLivraisonSql)) {
                    ps.setString(1, statut);
                    ps.setDate(2, new java.sql.Date(datePrevue.getTime()));
                    ps.setInt(3, idLivraison);
                    int rows = ps.executeUpdate();
                    conn.commit();
                    return rows > 0;
                }
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    // ── Supprimer une livraison par son ID ───────────────────────────────
    /**
     * Supprime la livraison. Grâce au ON DELETE CASCADE défini en SQL,
     * la suppression de la commande associée est automatique si besoin.
     * Ici on supprime uniquement la livraison ; la commande et le client
     * sont conservés pour l'historique.
     */
    public boolean supprimerLivraison(int idLivraison) throws SQLException {
        String sql = "DELETE FROM livraison WHERE id_livraison = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idLivraison);
            return ps.executeUpdate() > 0;
        }
    }

    // ── Helpers privés ────────────────────────────────────────────────────

    /** Trouve le client par email ou le crée s'il n'existe pas. */
    private int findOrCreateClient(Connection conn, String nomClient, String emailClient)
            throws SQLException {

        String findSql = "SELECT id_client FROM client WHERE email_client = ?";
        try (PreparedStatement ps = conn.prepareStatement(findSql)) {
            ps.setString(1, emailClient);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id_client");
                }
            }
        }
        // Client inexistant → création
        String insertSql = "INSERT INTO client (nom_client, email_client) VALUES (?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, nomClient);
            ps.setString(2, emailClient);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
                throw new SQLException("Échec création client.");
            }
        }
    }

    /** Crée une nouvelle commande et retourne son ID. */
    private int createCommande(Connection conn, String produit, int quantite, int clientId)
            throws SQLException {

        String sql = "INSERT INTO commande (produit, quantite, id_client) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, produit);
            ps.setInt(2, quantite);
            ps.setInt(3, clientId);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
                throw new SQLException("Échec création commande.");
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
