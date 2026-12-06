-- ============================================================================
--  Chapitre 3 — JDBC · schéma de travail
--  Reprend le script « scolarite.sql » du support (PDF p. 81) et y ajoute
--  les tables exigées par les TP 3.4 (transactions) et par la démonstration
--  des procédures stockées (PDF p. 90).
--
--  Exécution :  mysql -u root -p < schema-chap03.sql
-- ============================================================================

CREATE DATABASE IF NOT EXISTS gestion_scolaire
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE gestion_scolaire;

-- ---------------------------------------------------------------------------
--  1. Les deux tables du support (p. 81)
-- ---------------------------------------------------------------------------
DROP TABLE IF EXISTS operation;
DROP TABLE IF EXISTS compte;
DROP TABLE IF EXISTS etudiant;
DROP TABLE IF EXISTS filiere;

CREATE TABLE filiere (
  id      INT AUTO_INCREMENT PRIMARY KEY,
  libelle VARCHAR(80) NOT NULL UNIQUE
);

CREATE TABLE etudiant (
  id         INT AUTO_INCREMENT PRIMARY KEY,
  matricule  VARCHAR(20) NOT NULL UNIQUE,
  nom        VARCHAR(60) NOT NULL,
  prenom     VARCHAR(60) NOT NULL,
  email      VARCHAR(100),
  moyenne    DECIMAL(4,2) DEFAULT 0,
  filiere_id INT,
  CONSTRAINT fk_etu_filiere FOREIGN KEY (filiere_id) REFERENCES filiere(id)
);

INSERT INTO filiere(libelle) VALUES
  ('Génie Logiciel'), ('Réseaux et Télécoms'), ('Systèmes Embarqués');

INSERT INTO etudiant(matricule, nom, prenom, email, moyenne, filiere_id) VALUES
  ('E001', 'AGBO',   'Marie', 'marie.agbo@example.com', 14.50, 1),
  ('E002', 'DOSSOU', 'Jean',  'jean.dossou@example.com', 12.00, 2),
  ('E003', 'HOUNKPATIN', 'Awa', 'awa.h@example.com',     16.25, 1);

-- ---------------------------------------------------------------------------
--  2. Les comptes du TP 3.4 (virement type Mobile Money)
--     CHECK (solde >= 0) : c'est lui qui provoque l'échec du débit
--     quand le solde est insuffisant (support p. 86).
-- ---------------------------------------------------------------------------
CREATE TABLE compte (
  numero    VARCHAR(20) PRIMARY KEY,
  titulaire VARCHAR(80) NOT NULL,
  solde     DECIMAL(12,2) NOT NULL CHECK (solde >= 0)
) ENGINE=InnoDB;

INSERT INTO compte(numero, titulaire, solde) VALUES
  ('CPT-A', 'Alice', 50000.00),
  ('CPT-B', 'Bob',   20000.00),
  ('CPT-C', 'Chloé',     0.00);

-- Table d'historique alimentée DANS la même transaction que le virement.
CREATE TABLE operation (
  id          INT AUTO_INCREMENT PRIMARY KEY,
  date_op     TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  source      VARCHAR(20) NOT NULL,
  destination VARCHAR(20) NOT NULL,
  montant     DECIMAL(12,2) NOT NULL,
  CONSTRAINT fk_op_source FOREIGN KEY (source) REFERENCES compte(numero),
  CONSTRAINT fk_op_dest   FOREIGN KEY (destination) REFERENCES compte(numero)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------------
--  3. La procédure stockée du support (p. 90)
-- ---------------------------------------------------------------------------
-- DELIMITER est une commande du client mysql (pas du serveur) : elle évite que
-- le point-virgule interne au BEGIN ... END ne termine la commande.
DROP PROCEDURE IF EXISTS moyenne_filiere;
DELIMITER $$
CREATE PROCEDURE moyenne_filiere(IN p_filiere INT, OUT p_moyenne DECIMAL(5,2))
BEGIN
  SELECT COALESCE(AVG(moyenne), 0) INTO p_moyenne
  FROM etudiant WHERE filiere_id = p_filiere;
END$$
DELIMITER ;
