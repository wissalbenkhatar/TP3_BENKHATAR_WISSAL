package com.example.dao;

import com.example.model.Produit;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ProduitDaoJdbc implements ProduitDao {

    private static final String SELECT =
            "SELECT id, nom, description, prix, stock FROM produit";

    @Override
    public List<Produit> trouverTous() {
        return rechercher(null, null);
    }

    @Override
    public List<Produit> rechercher(String motCle, String tri) {
        // Un ? ne peut pas remplacer un nom de colonne : le tri passe par une liste blanche.
        String sql = SELECT + " WHERE nom LIKE ? ORDER BY " + clauseTri(tri);
        try (Connection c = FabriqueConnexion.obtenir();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, "%" + echapperLike(motCle) + "%");
            try (ResultSet rs = ps.executeQuery()) {
                List<Produit> resultat = new ArrayList<>();
                while (rs.next()) {
                    resultat.add(versProduit(rs));
                }
                return resultat;
            }
        } catch (SQLException e) {
            throw new DonneesException("Erreur lors de la recherche des produits.", e);
        }
    }

    @Override
    public Optional<Produit> trouverParId(long id) {
        try (Connection c = FabriqueConnexion.obtenir();
             PreparedStatement ps = c.prepareStatement(SELECT + " WHERE id = ?")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(versProduit(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DonneesException("Erreur lors de la lecture du produit " + id + ".", e);
        }
    }

    @Override
    public Produit creer(Produit produit) {
        String sql = "INSERT INTO produit (nom, description, prix, stock) VALUES (?, ?, ?, ?)";
        try (Connection c = FabriqueConnexion.obtenir();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, produit.getNom());
            ps.setString(2, produit.getDescription());
            ps.setBigDecimal(3, produit.getPrix());
            ps.setInt(4, produit.getStock());
            ps.executeUpdate();
            try (ResultSet cles = ps.getGeneratedKeys()) {
                if (cles.next()) {
                    produit.setId(cles.getLong(1));
                }
            }
            return produit;
        } catch (SQLException e) {
            throw new DonneesException("Erreur lors de la création du produit.", e);
        }
    }

    @Override
    public void modifier(Produit produit) {
        String sql = "UPDATE produit SET nom = ?, description = ?, prix = ?, stock = ? WHERE id = ?";
        try (Connection c = FabriqueConnexion.obtenir();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, produit.getNom());
            ps.setString(2, produit.getDescription());
            ps.setBigDecimal(3, produit.getPrix());
            ps.setInt(4, produit.getStock());
            ps.setLong(5, produit.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DonneesException("Erreur lors de la modification du produit.", e);
        }
    }

    @Override
    public void supprimer(long id) {
        try (Connection c = FabriqueConnexion.obtenir();
             PreparedStatement ps = c.prepareStatement("DELETE FROM produit WHERE id = ?")) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            // 1451 = "Cannot delete or update a parent row" (clé étrangère)
            if (e instanceof SQLIntegrityConstraintViolationException || e.getErrorCode() == 1451) {
                throw new ContrainteException(
                        "Impossible de supprimer ce produit : il a déjà été vendu.", e);
            }
            throw new DonneesException("Erreur lors de la suppression du produit " + id + ".", e);
        }
    }

    // ---------- utilitaires privés ----------

    private Produit versProduit(ResultSet rs) throws SQLException {
        return new Produit(
                rs.getLong("id"),
                rs.getString("nom"),
                rs.getString("description"),
                rs.getBigDecimal("prix"),
                rs.getInt("stock"));
    }

    /** Liste blanche : seules ces valeurs aboutissent dans le ORDER BY. */
    private static String clauseTri(String tri) {
        if (tri == null) {
            return "nom ASC, id ASC";
        }
        switch (tri) {
            case "prix":      return "prix ASC, id ASC";
            case "prix_desc": return "prix DESC, id ASC";
            case "stock":     return "stock ASC, id ASC";
            case "nom":
            default:          return "nom ASC, id ASC";
        }
    }

    /** Neutralise % et _ saisis par l'utilisateur (ils sont des jokers dans LIKE). */
    private static String echapperLike(String motCle) {
        if (motCle == null) {
            return "";
        }
        return motCle.trim()
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
    }
}
