package com.example.web;
import com.example.model.Produit;
import com.example.service.CatalogueService;
import com.example.service.RegleMetierException;
import com.example.service.VenteService;
import jakarta.ejb.EJB;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
@WebServlet("/ventes")
public class VenteServlet extends HttpServlet {
    private static final int QUANTITE_MAX=1000;
    @EJB private CatalogueService catalogueService;
    @EJB private VenteService venteService;
    @Override protected void doPost(HttpServletRequest req,HttpServletResponse resp)throws IOException{
        req.setCharacterEncoding("UTF-8"); HttpSession session=req.getSession();
        Long id=parseLong(req.getParameter("produitId")); Integer q=parseInt(req.getParameter("quantite"));
        if(id==null)session.setAttribute("flashErreur","Produit invalide.");
        else if(q==null||q<1||q>QUANTITE_MAX)session.setAttribute("flashErreur","La quantité doit être un entier entre 1 et "+QUANTITE_MAX+".");
        else {
            Produit p=catalogueService.trouver(id).orElse(null);
            if(p==null)session.setAttribute("flashErreur","Produit introuvable.");
            else try{venteService.vendre(id,q);session.setAttribute("flash","Vente enregistrée : "+q+" × « "+p.getNom()+" ».");}
            catch(RegleMetierException e){session.setAttribute("flashErreur",e.getMessage());}
        }
        resp.sendRedirect(req.getContextPath()+"/produits");
    }
    private static Long parseLong(String s){try{return s==null?null:Long.valueOf(s.trim());}catch(Exception e){return null;}}
    private static Integer parseInt(String s){try{return s==null?null:Integer.valueOf(s.trim());}catch(Exception e){return null;}}
}
