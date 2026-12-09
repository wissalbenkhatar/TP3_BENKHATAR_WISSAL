package com.example.listener;

import com.example.dao.ProduitDao;
import com.example.dao.ProduitDaoJdbc;
import com.example.dao.VenteDao;
import com.example.dao.VenteDaoJdbc;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

@WebListener
public class AppInitListener implements ServletContextListener {
    @Override
    public void contextInitialized(ServletContextEvent sce) {
        // Pour revenir au TP 3 : remplacer ProduitDaoJdbc par ProduitDaoMemoire (une seule ligne).
        ProduitDao produitDao = new ProduitDaoJdbc();
        sce.getServletContext().setAttribute("produitDao", produitDao);
        sce.getServletContext().setAttribute("venteDao", new VenteDaoJdbc());
    }
}
