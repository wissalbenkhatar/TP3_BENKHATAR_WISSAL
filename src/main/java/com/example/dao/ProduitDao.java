package com.example.dao;

import com.example.model.Produit;
import java.util.List;
import java.util.Optional;

public interface ProduitDao {
    List<Produit> trouverTous();
    List<Produit> rechercher(String motCle, String tri);   // motCle et tri peuvent être null
    Optional<Produit> trouverParId(long id);
    Produit creer(Produit produit);                        // renvoie le produit avec son id
    void modifier(Produit produit);
    void supprimer(long id);
}
