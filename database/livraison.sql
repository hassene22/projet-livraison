-- ============================================
-- Base de données : livraison
-- Projet Mini-JEE - Gestion des livraisons
-- ============================================

CREATE DATABASE IF NOT EXISTS livraison CHARACTER SET utf8 COLLATE utf8_general_ci;
USE livraison;

-- Table client
CREATE TABLE IF NOT EXISTS client (
    id_client INT AUTO_INCREMENT PRIMARY KEY,
    nom_client VARCHAR(100) NOT NULL,
    email_client VARCHAR(150) NOT NULL UNIQUE
);

-- Table commande
CREATE TABLE IF NOT EXISTS commande (
    id_commande INT AUTO_INCREMENT PRIMARY KEY,
    produit VARCHAR(200) NOT NULL,
    quantite INT NOT NULL DEFAULT 1,
    id_client INT NOT NULL,
    FOREIGN KEY (id_client) REFERENCES client(id_client) ON DELETE CASCADE
);

-- Table livraison
CREATE TABLE IF NOT EXISTS livraison (
    id_livraison INT AUTO_INCREMENT PRIMARY KEY,
    commande_id INT NOT NULL,
    statut ENUM('EN_PREPARATION', 'EN_ROUTE', 'LIVREE') NOT NULL DEFAULT 'EN_PREPARATION',
    date_prevue DATE NOT NULL,
    FOREIGN KEY (commande_id) REFERENCES commande(id_commande) ON DELETE CASCADE
);

-- ============================================
-- Données de test
-- ============================================

INSERT INTO client (nom_client, email_client) VALUES
('Ahmed Ben Ali', 'ahmed.benali@email.com'),
('Fatma Trabelsi', 'fatma.trabelsi@email.com'),
('Mohamed Khelil', 'mohamed.khelil@email.com'),
('Sonia Gharbi', 'sonia.gharbi@email.com');

INSERT INTO commande (produit, quantite, id_client) VALUES
('Ordinateur portable Dell', 2, 1),
('Smartphone Samsung Galaxy', 1, 2),
('Tablette iPad Pro', 3, 1),
('Imprimante HP LaserJet', 1, 3),
('Écran 27 pouces LG', 2, 4),
('Clavier mécanique Logitech', 5, 2);

INSERT INTO livraison (commande_id, statut, date_prevue) VALUES
(1, 'LIVREE', '2025-04-10'),
(2, 'EN_ROUTE', '2025-05-05'),
(3, 'EN_PREPARATION', '2025-05-15'),
(4, 'EN_ROUTE', '2025-05-03'),
(5, 'EN_PREPARATION', '2025-05-20'),
(6, 'LIVREE', '2025-04-25');
