CREATE DATABASE IF NOT EXISTS boutique CHARACTER SET utf8mb4;
CREATE USER IF NOT EXISTS 'boutique'@'localhost' IDENTIFIED BY 'boutique';
GRANT SELECT, INSERT, UPDATE, DELETE ON boutique.* TO 'boutique'@'localhost';

USE boutique;
DROP TABLE IF EXISTS vente;
DROP TABLE IF EXISTS produit;

CREATE TABLE produit (
  id          INT AUTO_INCREMENT PRIMARY KEY,
  nom         VARCHAR(50)  NOT NULL,
  description VARCHAR(255),
  prix        DECIMAL(10,2) NOT NULL CHECK (prix > 0),
  stock       INT NOT NULL DEFAULT 0 CHECK (stock >= 0)
) ENGINE = InnoDB;

CREATE TABLE vente (
  id            INT AUTO_INCREMENT PRIMARY KEY,
  produit_id    INT NOT NULL,
  quantite      INT NOT NULL CHECK (quantite > 0),
  prix_unitaire DECIMAL(10,2) NOT NULL,
  date_vente    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_vente_produit FOREIGN KEY (produit_id) REFERENCES produit (id)
) ENGINE = InnoDB;

INSERT INTO produit (nom, description, prix, stock) VALUES
  ('Laptop',  'Dell XPS 13',        9500.00, 5),
  ('Souris',  'Logitech MX Master',  650.00, 20),
  ('Clavier', 'Clavier mécanique',   249.00, 12),
  ('Écran',   'Écran 24 pouces',    1490.00, 0);
