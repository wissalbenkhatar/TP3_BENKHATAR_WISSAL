package com.example.dao;

import com.example.model.Produit;
import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

public class ProduitDaoMemoire implements ProduitDao {

    private final Map<Long, Produit> produits = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong(0);

    public ProduitDaoMemoire() {
        creer(new Produit(null, "Laptop", "Dell XPS 13", new BigDecimal("9500.00"), 5));
        creer(new Produit(null, "Souris", "Logitech MX Master", new BigDecimal("650.00"), 20));
        creer(new Produit(null, "Clavier", "Clavier mécanique", new BigDecimal("249.00"), 12));
        creer(new Produit(null, "Écran", "Écran 24 pouces", new BigDecimal("1490.00"), 0));
    }

    @Override
    public List<Produit> trouverTous() {
        return rechercher(null, null);
    }

    @Override
    public List<Produit> rechercher(String motCle, String tri) {
        String aiguille = motCle == null ? "" : motCle.trim().toLowerCase(Locale.ROOT);
        return produits.values().stream()
                .filter(p -> p.getNom() != null
                        && p.getNom().toLowerCase(Locale.ROOT).contains(aiguille))
                .sorted(comparateur(tri))
                .collect(Collectors.toList());
    }

    private static Comparator<Produit> comparateur(String tri) {
        Comparator<Produit> parNom = Comparator
                .comparing(Produit::getNom, String.CASE_INSENSITIVE_ORDER)
                .thenComparing(Produit::getId);
        if (tri == null) {
            return parNom;
        }
        switch (tri) {
            case "prix":      return Comparator.comparing(Produit::getPrix).thenComparing(Produit::getId);
            case "prix_desc": return Comparator.comparing(Produit::getPrix).reversed().thenComparing(Produit::getId);
            case "stock":     return Comparator.comparingInt(Produit::getStock).thenComparing(Produit::getId);
            default:          return parNom;
        }
    }

    @Override
    public Optional<Produit> trouverParId(long id) {
        return Optional.ofNullable(produits.get(id));
    }

    @Override
    public Produit creer(Produit produit) {
        produit.setId(sequence.incrementAndGet());
        produits.put(produit.getId(), produit);
        return produit;
    }

    @Override
    public void modifier(Produit produit) {
        if (produit.getId() != null) {
            produits.put(produit.getId(), produit);
        }
    }

    @Override
    public void supprimer(long id) {
        produits.remove(id);
    }
}
