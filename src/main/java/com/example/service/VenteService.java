package com.example.service;

import com.example.dao.ProduitDao;
import com.example.dao.VenteDao;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;

@Stateless
public class VenteService {
    @Inject private ProduitDao produitDao;
    @Inject private VenteDao venteDao;

    public void vendre(long produitId,int quantite){
        if(quantite<=0) throw new RegleMetierException("La quantité doit être positive.");
        if(produitDao.trouverParId(produitId).isEmpty()) throw new RegleMetierException("Produit introuvable.");
        if(!produitDao.diminuerStock(produitId,quantite))
            throw new StockInsuffisantException("Stock insuffisant pour le produit "+produitId+" (quantité demandée : "+quantite+").");
        venteDao.enregistrer(produitId,quantite);
    }
}
