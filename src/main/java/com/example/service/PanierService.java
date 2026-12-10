package com.example.service;

import com.example.model.LignePanier;
import com.example.model.Produit;
import jakarta.ejb.Remove;
import jakarta.ejb.Stateful;
import jakarta.ejb.StatefulTimeout;
import jakarta.ejb.TransactionAttribute;
import jakarta.ejb.TransactionAttributeType;
import jakarta.inject.Inject;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.TimeUnit;

@Stateful(name="PanierService")
@StatefulTimeout(value=20,unit=TimeUnit.MINUTES)
public class PanierService implements Serializable {
    private static final long serialVersionUID=1L;
    private final Map<Long,LignePanier> lignes=new LinkedHashMap<>();
    @Inject private CatalogueService catalogueService;
    @Inject private VenteService venteService;

    public void ajouter(long produitId,int quantite){
        if(quantite<=0) throw new RegleMetierException("La quantité doit être positive.");
        Produit p=catalogueService.trouver(produitId).orElseThrow(()->new RegleMetierException("Produit introuvable."));
        LignePanier existante=lignes.get(produitId);
        int nouvelleQuantite=quantite+(existante==null?0:existante.getQuantite());
        if(nouvelleQuantite>p.getStock()) throw new RegleMetierException("La quantité demandée dépasse le stock disponible pour « "+p.getNom()+" ».");
        if(existante==null) lignes.put(produitId,new LignePanier(p,quantite)); else existante.setQuantite(nouvelleQuantite);
    }
    public void retirer(long produitId){lignes.remove(produitId);}
    public List<LignePanier> getLignes(){return new ArrayList<>(lignes.values());}
    public BigDecimal getTotal(){return lignes.values().stream().map(LignePanier::getSousTotal).reduce(BigDecimal.ZERO,BigDecimal::add);}

    @Remove(retainIfException=true)
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public void commander(){
        if(lignes.isEmpty()) throw new RegleMetierException("Votre panier est vide.");
        // Tous les appels VenteService participent à la transaction JTA de cette méthode.
        for(LignePanier ligne:new ArrayList<>(lignes.values()))
            venteService.vendre(ligne.getProduit().getId(),ligne.getQuantite());
        lignes.clear();
    }
}
