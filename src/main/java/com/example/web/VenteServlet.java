package com.example.web;

import com.example.dao.ProduitDao;
import com.example.dao.StockInsuffisantException;
import com.example.dao.VenteDao;
import com.example.model.Produit;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Optional;

@WebServlet("/ventes")
public class VenteServlet extends HttpServlet {

    private static final int QUANTITE_MAX = 1000;

    private ProduitDao produitDao;
    private VenteDao venteDao;

    @Override
    public void init() {
        produitDao = (ProduitDao) getServletContext().getAttribute("produitDao");
        venteDao = (VenteDao) getServletContext().getAttribute("venteDao");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        req.setCharacterEncoding("UTF-8");
        HttpSession session = req.getSession();

        Long produitId = parseLong(req.getParameter("produitId"));
        Integer quantite = parseInt(req.getParameter("quantite"));

        if (produitId == null) {
            session.setAttribute("flashErreur", "Produit invalide.");
        } else if (quantite == null || quantite < 1 || quantite > QUANTITE_MAX) {
            session.setAttribute("flashErreur",
                    "La quantité doit être un entier entre 1 et " + QUANTITE_MAX + ".");
        } else {
            Optional<Produit> p = produitDao.trouverParId(produitId);
            if (p.isEmpty()) {
                session.setAttribute("flashErreur", "Produit introuvable.");
            } else {
                String nom = p.get().getNom();
                try {
                    venteDao.vendre(produitId, quantite);
                    session.setAttribute("flash",
                            "Vente enregistrée : " + quantite + " × « " + nom + " ».");
                } catch (StockInsuffisantException e) {
                    session.setAttribute("flashErreur",
                            "Stock insuffisant pour « " + nom + " » : impossible de vendre "
                                    + quantite + " unité(s).");
                }
                // toute autre DonneesException remonte vers erreur-bd.jsp (web.xml)
            }
        }
        resp.sendRedirect(req.getContextPath() + "/produits");
    }

    private static Long parseLong(String s) {
        try {
            return s == null ? null : Long.valueOf(s.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static Integer parseInt(String s) {
        try {
            return s == null ? null : Integer.valueOf(s.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
