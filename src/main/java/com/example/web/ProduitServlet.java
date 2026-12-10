package com.example.web;

import com.example.model.Produit;
import com.example.service.CatalogueService;
import com.example.service.RegleMetierException;
import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@WebServlet("/produits")
public class ProduitServlet extends HttpServlet {
    private static final String VUE_LISTE="/WEB-INF/views/produits/list.jsp";
    private static final String VUE_FORM="/WEB-INF/views/produits/form.jsp";
    @EJB private CatalogueService catalogueService;

    @Override protected void doGet(HttpServletRequest req,HttpServletResponse resp)throws ServletException,IOException{
        String action=req.getParameter("action");
        if(action==null){req.setAttribute("produits",catalogueService.lister(req.getParameter("q"),req.getParameter("tri")));req.getRequestDispatcher(VUE_LISTE).forward(req,resp);return;}
        if("new".equals(action)){req.setAttribute("produit",new Produit());req.getRequestDispatcher(VUE_FORM).forward(req,resp);return;}
        if("edit".equals(action)){
            Long id=parseId(req.getParameter("id"));
            Produit p=id==null?null:catalogueService.trouver(id).orElse(null);
            if(p==null){resp.sendError(404);return;} req.setAttribute("produit",p);req.getRequestDispatcher(VUE_FORM).forward(req,resp);return;
        }
        resp.sendError(404);
    }

    @Override protected void doPost(HttpServletRequest req,HttpServletResponse resp)throws ServletException,IOException{
        req.setCharacterEncoding("UTF-8"); String base=req.getContextPath()+"/produits";
        if("delete".equals(req.getParameter("action"))){
            Long id=parseId(req.getParameter("id"));
            try{if(id==null)throw new RegleMetierException("Identifiant invalide.");
                String nom=catalogueService.trouver(id).map(Produit::getNom).orElse("Produit");
                catalogueService.supprimer(id);req.getSession().setAttribute("flash","Produit « "+nom+" » supprimé.");
            }catch(RegleMetierException e){req.getSession().setAttribute("flashErreur",e.getMessage());}
            resp.sendRedirect(base);return;
        }
        String idStr=trim(req.getParameter("id")); Long id=null;
        if(!idStr.isEmpty()){id=parseId(idStr);if(id==null||catalogueService.trouver(id).isEmpty()){resp.sendError(404);return;}}
        String nom=trim(req.getParameter("nom")),description=trim(req.getParameter("description"));
        String prixStr=trim(req.getParameter("prix")).replace(',','.'); String stockStr=trim(req.getParameter("stock"));
        Map<String,String> erreurs=new HashMap<>();
        if(nom.isEmpty())erreurs.put("nom","Le nom est obligatoire."); else if(nom.length()<2||nom.length()>50)erreurs.put("nom","Le nom doit contenir entre 2 et 50 caractères.");
        BigDecimal prix=null;
        try{if(prixStr.isEmpty())throw new NumberFormatException();prix=new BigDecimal(prixStr);if(prix.compareTo(BigDecimal.ZERO)<=0)erreurs.put("prix","Le prix doit être strictement positif.");}
        catch(NumberFormatException e){erreurs.put("prix","Le prix doit être un nombre décimal positif.");}
        int stock=0;
        if(!stockStr.isEmpty())try{stock=Integer.parseInt(stockStr);if(stock<0)erreurs.put("stock","Le stock doit être supérieur ou égal à zéro.");}
        catch(NumberFormatException e){erreurs.put("stock","Le stock doit être un entier.");}
        if(description.length()>255)erreurs.put("description","La description ne doit pas dépasser 255 caractères.");
        Produit produit=new Produit(id,nom,description,prix,stock);
        if(!erreurs.isEmpty()){req.setAttribute("erreurs",erreurs);req.setAttribute("produit",produit);req.getRequestDispatcher(VUE_FORM).forward(req,resp);return;}
        try{catalogueService.enregistrer(produit);req.getSession().setAttribute("flash","Produit « "+produit.getNom()+" » enregistré.");}
        catch(RegleMetierException e){req.setAttribute("erreurs",erreurs);req.setAttribute("produit",produit);req.setAttribute("erreurGenerale",e.getMessage());req.getRequestDispatcher(VUE_FORM).forward(req,resp);return;}
        resp.sendRedirect(base);
    }
    private static String trim(String s){return s==null?"":s.trim();}
    private static Long parseId(String s){try{return s==null?null:Long.valueOf(s.trim());}catch(NumberFormatException e){return null;}}
}
