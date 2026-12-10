package com.example.web;

import com.example.service.PanierService;
import com.example.service.RegleMetierException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import java.io.IOException;

@WebServlet("/panier")
public class PanierServlet extends HttpServlet {
    private static final String CLE="panierEJB";
    private PanierService obtenirPanier(HttpSession session)throws NamingException{
        PanierService panier=(PanierService)session.getAttribute(CLE);
        if(panier==null){
            InitialContext ctx=new InitialContext();
            try{panier=(PanierService)ctx.lookup("java:module/PanierService");}
            catch(NamingException e){panier=(PanierService)ctx.lookup("java:module/PanierService!com.example.service.PanierService");}
            session.setAttribute(CLE,panier);
        }
        return panier;
    }
    @Override protected void doGet(HttpServletRequest req,HttpServletResponse resp)throws ServletException,IOException{
        try{PanierService panier=obtenirPanier(req.getSession());req.setAttribute("lignes",panier.getLignes());req.setAttribute("total",panier.getTotal());req.getRequestDispatcher("/WEB-INF/views/panier.jsp").forward(req,resp);}
        catch(NamingException e){throw new ServletException("Impossible de créer le panier EJB.",e);}
    }
    @Override protected void doPost(HttpServletRequest req,HttpServletResponse resp)throws ServletException,IOException{
        req.setCharacterEncoding("UTF-8");HttpSession session=req.getSession();String action=req.getParameter("action");
        try{
            PanierService panier=obtenirPanier(session);
            if("ajouter".equals(action)){
                long id=Long.parseLong(req.getParameter("produitId"));int q=Integer.parseInt(req.getParameter("quantite"));
                panier.ajouter(id,q);session.setAttribute("flash","Produit ajouté au panier.");
            }else if("retirer".equals(action)){
                long id=Long.parseLong(req.getParameter("produitId"));panier.retirer(id);session.setAttribute("flash","Ligne retirée du panier.");
            }else if("commander".equals(action)){
                panier.commander();session.removeAttribute(CLE);session.setAttribute("flash","Commande effectuée avec succès.");
            }else session.setAttribute("flashErreur","Action inconnue.");
        }catch(NumberFormatException e){session.setAttribute("flashErreur","Identifiant ou quantité invalide.");}
        catch(RegleMetierException e){session.setAttribute("flashErreur",e.getMessage());}
        catch(NamingException e){throw new ServletException("Impossible d'accéder au panier EJB.",e);}
        resp.sendRedirect(req.getContextPath()+"/panier");
    }
}
