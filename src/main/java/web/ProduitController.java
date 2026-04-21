package controller;

import javax.servlet.ServletException;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.Collections;
import java.util.List;

import models.Produit;
import services.ProduitMetier;
import services.ProduitMetierImpl;

public class ProduitController extends HttpServlet {

    private static final ProduitMetier metier = ProduitMetierImpl.getInstance();

    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String action = req.getParameter("action");

        if (action == null) action = "list";

        switch (action) {

            //  LIST 
            case "list":

                String searchId = req.getParameter("searchId");
                if (searchId == null || searchId.trim().isEmpty()) {
                    searchId = req.getParameter("idProduit");
                }

                List<Produit> produits;

                if (searchId != null && !searchId.trim().isEmpty()) {
                    try {
                        Long id = Long.parseLong(searchId);
                        Produit produit = metier.getProduitById(id);

                        if (produit != null) {
                            produits = Collections.singletonList(produit);
                        } else {
                            produits = Collections.emptyList();
                            req.setAttribute("searchError", "Produit non trouvé");
                        }

                    } catch (NumberFormatException e) {
                        produits = Collections.emptyList();
                        req.setAttribute("searchError", "ID invalide");
                    }
                } else {
                    produits = metier.getAllProduits();
                }

                req.setAttribute("listeProduits", produits);
                req.getRequestDispatcher("/WEB-INF/views/listProduits.jsp").forward(req, resp);
                break;


            //  DELETE 
            case "delete":

                Long idDelete = Long.parseLong(req.getParameter("id"));
                metier.deleteProduit(idDelete);

                resp.sendRedirect(req.getContextPath() + "/produit?action=list");
                break;


            //  EDIT 
            case "edit":

                Long idEdit = Long.parseLong(req.getParameter("id"));
                Produit p = metier.getProduitById(idEdit);

                req.setAttribute("produitEdit", p);
                req.setAttribute("listeProduits", metier.getAllProduits());

                req.getRequestDispatcher("/WEB-INF/views/listProduits.jsp").forward(req, resp);
                break;
        }
    }

    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String action = req.getParameter("action");

        switch (action) {

            // ADD
            case "add":

                String nom = req.getParameter("nom");
                String description = req.getParameter("description");
                Double prix = Double.parseDouble(req.getParameter("prix"));

                Produit newProduit = new Produit(nom, description, prix);

                metier.addProduit(newProduit);

                req.setAttribute("listeProduits", metier.getAllProduits());
                req.getRequestDispatcher("/WEB-INF/views/listProduits.jsp").forward(req, resp);
                break;


            // UPDATE
            case "update":

                Long id = Long.parseLong(req.getParameter("id"));
                nom = req.getParameter("nom");
                description = req.getParameter("description");
                prix = Double.parseDouble(req.getParameter("prix"));

                Produit updatedProduit = new Produit();
                updatedProduit.setIdProduit(id);
                updatedProduit.setNom(nom);
                updatedProduit.setDescription(description);
                updatedProduit.setPrix(prix);

                metier.updateProduit(updatedProduit);

                req.setAttribute("listeProduits", metier.getAllProduits());
                req.getRequestDispatcher("/WEB-INF/views/listProduits.jsp").forward(req, resp);
                break;
        }
    }
}