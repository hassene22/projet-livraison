package util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Utilitaire de connexion à la base de données MySQL (phpMyAdmin)
 * Base de données : livraison
 */
public class DBConnection {

    // ── Paramètres de connexion ───────────────────────────────────────────
    private static final String URL      = "jdbc:mysql://localhost:3306/livraison?useSSL=false&serverTimezone=UTC&characterEncoding=utf8";
    private static final String USER     = "root";
    private static final String PASSWORD = "";          // Mot de passe phpMyAdmin (vide par défaut en local)
    private static final String DRIVER   = "com.mysql.cj.jdbc.Driver";

    // Connexion singleton (simple, suffisant pour un mini-projet)
    private static Connection connection = null;

    /**
     * Retourne une connexion ouverte (la crée si nécessaire).
     */
    public static Connection getConnection() throws SQLException {
        try {
            if (connection == null || connection.isClosed()) {
                Class.forName(DRIVER);
                connection = DriverManager.getConnection(URL, USER, PASSWORD);
                System.out.println("[DB] Connexion établie avec la base 'livraison'.");
            }
        } catch (ClassNotFoundException e) {
            throw new SQLException("Driver MySQL introuvable. Ajoutez mysql-connector-j.jar au projet.", e);
        }
        return connection;
    }

    /**
     * Ferme la connexion si elle est ouverte.
     */
    public static void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
                connection = null;
                System.out.println("[DB] Connexion fermée.");
            } catch (SQLException e) {
                System.err.println("[DB] Erreur à la fermeture : " + e.getMessage());
            }
        }
    }
}
