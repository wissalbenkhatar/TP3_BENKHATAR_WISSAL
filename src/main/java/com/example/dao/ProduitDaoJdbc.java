
package com.example.dao;

import com.example.model.Produit;
import jakarta.annotation.Resource;
import jakarta.enterprise.context.ApplicationScoped;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class ProduitDaoJdbc implements ProduitDao {

    @Resource(name = "jdbc/boutique")
    private DataSource dataSource;

    private static final String SELECT =
            "SELECT id, nom, description, prix, stock FROM produit";

    @Override
    public List<Produit> trouverTous() {
        return rechercher(null, null);
    }

    @Override
    public List<Produit> rechercher(String motCle, String tri) {
        String sql = SELECT + " WHERE nom LIKE ? ORDER BY " + clauseTri(tri);

        try (Connection c = dataSource.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, "%" + echapperLike(motCle) + "%");

            try (ResultSet rs = ps.executeQuery()) {
                List<Produit> liste = new ArrayList<>();

                while (rs.next()) {
                    liste.add(versProduit(rs));
                }

                return liste;
            }

        } catch (SQLException e) {
            throw new DonneesException(
                    "Erreur lors de la recherche des produits.", e);
        }
    }

    @Override
    public Optional<Produit> trouverParId(long id) {
        try (Connection c = dataSource.getConnection();
             PreparedStatement ps =
                     c.prepareStatement(SELECT + " WHERE id=?")) {

            ps.setLong(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next()
                        ? Optional.of(versProduit(rs))
                        : Optional.empty();
            }

        } catch (SQLException e) {
            throw new DonneesException(
                    "Erreur lors de la lecture du produit " + id + ".", e);
        }
    }

    @Override
    public Produit creer(Produit p) {
        String sql =
                "INSERT INTO produit(nom,description,prix,stock) VALUES(?,?,?,?)";

        try (Connection c = dataSource.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, p.getNom());
            ps.setString(2, p.getDescription());
            ps.setBigDecimal(3, p.getPrix());
            ps.setInt(4, p.getStock());

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    p.setId(keys.getLong(1));
                }
            }

            return p;

        } catch (SQLException e) {
            throw new DonneesException(
                    "Erreur lors de la création du produit.", e);
        }
    }

    @Override
    public void modifier(Produit p) {
        String sql =
                "UPDATE produit SET nom=?,description=?,prix=?,stock=? WHERE id=?";

        try (Connection c = dataSource.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, p.getNom());
            ps.setString(2, p.getDescription());
            ps.setBigDecimal(3, p.getPrix());
            ps.setInt(4, p.getStock());
            ps.setLong(5, p.getId());

            if (ps.executeUpdate() == 0) {
                throw new RegleTechniqueException(
                        "Produit introuvable : " + p.getId());
            }

        } catch (SQLException e) {
            throw new DonneesException(
                    "Erreur lors de la modification du produit.", e);
        }
    }

    @Override
    public void supprimer(long id) {
        try (Connection c = dataSource.getConnection();
             PreparedStatement ps =
                     c.prepareStatement("DELETE FROM produit WHERE id=?")) {

            ps.setLong(1, id);
            ps.executeUpdate();

        } catch (SQLException e) {
            if (e instanceof SQLIntegrityConstraintViolationException
                    || e.getErrorCode() == 1451) {

                throw new ContrainteException(
                        "Impossible de supprimer ce produit : il a déjà été vendu.",
                        e);
            }

            throw new DonneesException(
                    "Erreur lors de la suppression du produit " + id + ".", e);
        }
    }

    @Override
    public boolean diminuerStock(long id, int quantite) {
        if (quantite <= 0) {
            throw new IllegalArgumentException(
                    "La quantité doit être positive.");
        }

        String sql =
                "UPDATE produit SET stock=stock-? WHERE id=? AND stock>=?";

        try (Connection c = dataSource.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, quantite);
            ps.setLong(2, id);
            ps.setInt(3, quantite);

            return ps.executeUpdate() == 1;

        } catch (SQLException e) {
            throw new DonneesException(
                    "Erreur lors de la diminution du stock.", e);
        }
    }

    private Produit versProduit(ResultSet rs) throws SQLException {
        return new Produit(
                rs.getLong("id"),
                rs.getString("nom"),
                rs.getString("description"),
                rs.getBigDecimal("prix"),
                rs.getInt("stock")
        );
    }

    private static String clauseTri(String tri) {
        if ("prix".equals(tri)) {
            return "prix ASC,id ASC";
        }

        if ("prix_desc".equals(tri)) {
            return "prix DESC,id ASC";
        }

        if ("stock".equals(tri)) {
            return "stock ASC,id ASC";
        }

        return "nom ASC,id ASC";
    }

    private static String echapperLike(String s) {
        return s == null ? "" : s.trim()
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
    }
}
