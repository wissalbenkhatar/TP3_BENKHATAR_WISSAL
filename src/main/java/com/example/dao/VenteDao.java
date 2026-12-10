package com.example.dao;
public interface VenteDao {
    void enregistrer(long produitId, int quantite);
    long compterPourProduit(long produitId);
}
