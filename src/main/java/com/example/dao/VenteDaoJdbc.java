package com.example.dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class VenteDaoJdbc implements VenteDao {

    @Override
    public void vendre(long produitId, int quantite) {
        // Une seule connexion pour les deux écritures : c'est ce qui rend la transaction possible.
        try (Connection c = FabriqueConnexion.obtenir()) {
            c.setAutoCommit(false);
            try {
                diminuerStock(c, produitId, quantite);              // écriture 1
                BigDecimal prix = lirePrix(c, produitId);
                insererVente(c, produitId, quantite, prix);         // écriture 2
                c.commit();
            } catch (SQLException e) {
                annuler(c, e);
                throw new DonneesException("Erreur lors de l'enregistrement de la vente.", e);
            } catch (RuntimeException e) {   // dont StockInsuffisantException
                annuler(c, e);
                throw e;
            }
        } catch (SQLException e) {
            throw new DonneesException("Erreur de connexion lors de la vente.", e);
        }
    }

    /** Décrémente le stock seulement s'il suffit (test et écriture en une seule instruction). */
    private void diminuerStock(Connection c, long produitId, int quantite) throws SQLException {
        String sql = "UPDATE produit SET stock = stock - ? WHERE id = ? AND stock >= ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, quantite);
            ps.setLong(2, produitId);
            ps.setInt(3, quantite);
            if (ps.executeUpdate() == 0) {
                if (!produitExiste(c, produitId)) {
                    throw new DonneesException("Produit introuvable : " + produitId);
                }
                throw new StockInsuffisantException(
                        "Stock insuffisant pour le produit " + produitId + " (demandé : " + quantite + ").");
            }
        }
    }

    private boolean produitExiste(Connection c, long produitId) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT id FROM produit WHERE id = ?")) {
            ps.setLong(1, produitId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private BigDecimal lirePrix(Connection c, long produitId) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT prix FROM produit WHERE id = ?")) {
            ps.setLong(1, produitId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new DonneesException("Produit introuvable : " + produitId);
                }
                return rs.getBigDecimal("prix");
            }
        }
    }

    private void insererVente(Connection c, long produitId, int quantite, BigDecimal prix)
            throws SQLException {
        String sql = "INSERT INTO vente (produit_id, quantite, prix_unitaire) VALUES (?, ?, ?)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, produitId);
            ps.setInt(2, quantite);
            ps.setBigDecimal(3, prix);
            ps.executeUpdate();
        }
    }

    private void annuler(Connection c, Exception cause) {
        try {
            c.rollback();
        } catch (SQLException e) {
            cause.addSuppressed(e);
        }
    }
}
