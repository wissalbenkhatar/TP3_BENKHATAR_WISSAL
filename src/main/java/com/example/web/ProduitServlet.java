package com.example.web;

import com.example.dao.ContrainteException;
import com.example.dao.ProduitDao;
import com.example.model.Produit;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@WebServlet("/produits")
public class ProduitServlet extends HttpServlet {

    private static final String VUE_LISTE = "/WEB-INF/views/produits/list.jsp";
    private static final String VUE_FORM = "/WEB-INF/views/produits/form.jsp";

    private ProduitDao dao;

    @Override
    public void init() {
        dao = (ProduitDao) getServletContext().getAttribute("produitDao");
    }

    // GET
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String action = req.getParameter("action");

        if (action == null) {
            req.setAttribute("produits", dao.rechercher(req.getParameter("q"), req.getParameter("tri")));
            req.getRequestDispatcher(VUE_LISTE).forward(req, resp);

        } else if ("new".equals(action)) {
            req.setAttribute("produit", new Produit());
            req.getRequestDispatcher(VUE_FORM).forward(req, resp);

        } else if ("edit".equals(action)) {
            Long id = parseId(req.getParameter("id"));
            Optional<Produit> p = (id == null) ? Optional.empty() : dao.trouverParId(id);
            if (p.isEmpty()) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            req.setAttribute("produit", p.get());
            req.getRequestDispatcher(VUE_FORM).forward(req, resp);

        } else {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    // POST
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String base = req.getContextPath() + "/produits";

        // Suppression
        if ("delete".equals(req.getParameter("action"))) {
            Long id = parseId(req.getParameter("id"));
            Optional<Produit> p = (id == null) ? Optional.empty() : dao.trouverParId(id);
            if (p.isPresent()) {
                try {
                    dao.supprimer(id);
                    req.getSession().setAttribute("flash",
                            "Produit « " + p.get().getNom() + " » supprimé.");
                } catch (ContrainteException e) {
                    req.getSession().setAttribute("flashErreur",
                            "Impossible de supprimer « " + p.get().getNom()
                                    + " » : ce produit a déjà été vendu.");
                }
            }
            resp.sendRedirect(base);
            return;
        }

        // Création / modification
        String idStr = req.getParameter("id");
        Long id = null;
        if (idStr != null && !idStr.isBlank()) {
            id = parseId(idStr);
            if (id == null || dao.trouverParId(id).isEmpty()) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
        }

        String nom = trim(req.getParameter("nom"));
        String description = trim(req.getParameter("description"));
        String prixStr = trim(req.getParameter("prix")).replace(',', '.');
        String stockStr = trim(req.getParameter("stock"));

        // Validation
        Map<String, String> erreurs = new HashMap<>();

        if (nom.isEmpty()) {
            erreurs.put("nom", "Le nom est obligatoire.");
        } else if (nom.length() < 2 || nom.length() > 50) {
            erreurs.put("nom", "Le nom doit contenir entre 2 et 50 caractères.");
        }

        BigDecimal prix = null;
        if (prixStr.isEmpty()) {
            erreurs.put("prix", "Le prix est obligatoire.");
        } else {
            try {
                prix = new BigDecimal(prixStr);
                if (prix.compareTo(BigDecimal.ZERO) <= 0) {
                    erreurs.put("prix", "Le prix doit être strictement positif.");
                }
            } catch (NumberFormatException e) {
                erreurs.put("prix", "Le prix doit être un nombre décimal.");
                prix = null;
            }
        }

        int stock = 0; // vide = 0
        if (!stockStr.isEmpty()) {
            try {
                stock = Integer.parseInt(stockStr);
                if (stock < 0) {
                    erreurs.put("stock", "Le stock doit être un entier supérieur ou égal à 0.");
                }
            } catch (NumberFormatException e) {
                erreurs.put("stock", "Le stock doit être un nombre entier.");
                stock = 0;
            }
        }

        if (description.length() > 255) {
            erreurs.put("description", "La description ne doit pas dépasser 255 caractères.");
        }

        Produit produit = new Produit(id, nom, description, prix, stock);

        if (!erreurs.isEmpty()) {
            req.setAttribute("erreurs", erreurs);
            req.setAttribute("produit", produit);
            req.getRequestDispatcher(VUE_FORM).forward(req, resp);
            return;
        }

        boolean creation = (id == null);
        if (creation) {
            dao.creer(produit);
        } else {
            dao.modifier(produit);
        }
        req.getSession().setAttribute("flash",
                "Produit « " + produit.getNom() + " » " + (creation ? "enregistré." : "modifié."));
        resp.sendRedirect(base);
    }

    // Utilitaires
    private static String trim(String s) {
        return s == null ? "" : s.trim();
    }

    private static Long parseId(String s) {
        if (s == null || s.isBlank()) {
            return null;
        }
        try {
            return Long.valueOf(s.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
