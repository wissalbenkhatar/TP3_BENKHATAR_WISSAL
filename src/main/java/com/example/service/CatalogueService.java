package com.example.service;

import com.example.dao.ProduitDao;
import com.example.dao.VenteDao;
import com.example.model.Produit;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import java.util.List;
import java.util.Optional;

@Stateless
public class CatalogueService {
    @Inject private ProduitDao produitDao;
    @Inject private VenteDao venteDao;

    public List<Produit> lister(String motCle,String tri){return produitDao.rechercher(motCle,tri);}
    public Optional<Produit> trouver(long id){return produitDao.trouverParId(id);}
    public Produit enregistrer(Produit produit){
        if(produit.getId()==null) return produitDao.creer(produit);
        produitDao.modifier(produit); return produit;
    }
    public void supprimer(long id){
        if(produitDao.trouverParId(id).isEmpty()) throw new RegleMetierException("Le produit demandé n'existe pas.");
        if(venteDao.compterPourProduit(id)>0) throw new RegleMetierException("Impossible de supprimer ce produit : il a déjà été vendu.");
        produitDao.supprimer(id);
    }
}
