package com.example.dao;

public interface VenteDao {
    /**
     * Vend {@code quantite} unités du produit : diminue le stock et enregistre la vente,
     * de façon atomique (transaction).
     *
     * @throws StockInsuffisantException si le stock ne suffit pas
     * @throws DonneesException          pour toute autre erreur d'accès aux données
     */
    void vendre(long produitId, int quantite);
}
