package com.example.model;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;
import java.util.Locale;

public class ProduitDAO {
    private final Map<Long, Produit> produits = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong(0);

    public ProduitDAO() {
        save(new Produit(null, "Laptop", "Dell XPS 13", new BigDecimal("9500.00"), 5));
        save(new Produit(null, "Souris", "Logitech MX Master", new BigDecimal("650.00"), 20));
    }

    public List<Produit> findAll() {
        return produits.values().stream()
                .sorted(Comparator.comparing(Produit::getId))
                .collect(Collectors.toList());
    }

    public Produit findById(Long id) {
        return id == null ? null : produits.get(id);
    }

    public void save(Produit p) {
        if (p.getId() == null) {
            p.setId(sequence.incrementAndGet());
        }
        produits.put(p.getId(), p);
    }

    public void delete(Long id) {
        if (id != null) {
            produits.remove(id);
        }
    }
    
    public List<Produit> searchByNom(String q) {
        String needle = q.trim().toLowerCase(Locale.ROOT);
        return findAll().stream()
                .filter(p -> p.getNom() != null
                        && p.getNom().toLowerCase(Locale.ROOT).contains(needle))
                .collect(Collectors.toList());
    }
}