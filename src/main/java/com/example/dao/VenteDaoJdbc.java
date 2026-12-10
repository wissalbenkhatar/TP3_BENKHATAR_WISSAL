package com.example.dao;

import jakarta.annotation.Resource;
import jakarta.enterprise.context.ApplicationScoped;
import javax.sql.DataSource;
import java.sql.*;

@ApplicationScoped
public class VenteDaoJdbc implements VenteDao {
    @Resource(name="jdbc/boutique") private DataSource dataSource;

    @Override public void enregistrer(long produitId,int quantite) {
        String sql="INSERT INTO vente(produit_id,quantite,prix_unitaire) SELECT id,?,prix FROM produit WHERE id=?";
        try(Connection c=dataSource.getConnection();PreparedStatement ps=c.prepareStatement(sql)) {
            ps.setInt(1,quantite); ps.setLong(2,produitId);
            if(ps.executeUpdate()!=1) throw new DonneesException("Produit introuvable : "+produitId);
        } catch(SQLException e) { throw new DonneesException("Erreur lors de l'enregistrement de la vente.",e); }
    }

    @Override public long compterPourProduit(long produitId) {
        try(Connection c=dataSource.getConnection();PreparedStatement ps=c.prepareStatement("SELECT COUNT(*) FROM vente WHERE produit_id=?")) {
            ps.setLong(1,produitId);
            try(ResultSet rs=ps.executeQuery()){rs.next();return rs.getLong(1);}
        } catch(SQLException e) { throw new DonneesException("Erreur lors du comptage des ventes.",e); }
    }
}
