
package com.example.web;

import ma.eniad.app.service.CatalogueService;
import ma.eniad.app.service.RegleMetierException;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

import com.example.model.Produit;

import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/produits")
public class ProduitServlet extends HttpServlet {

    @EJB
    private CatalogueService catalogueService;

    @Override
    protected void doGet(HttpServletRequest req,
                         HttpServletResponse resp)
            throws ServletException, IOException {

        String action = req.getParameter("action");

        if (action == null || action.isEmpty()) {

            String motCle = req.getParameter("motCle");
            String tri = req.getParameter("tri");

            req.setAttribute("produits",
                    catalogueService.lister(motCle, tri));

            req.setAttribute("motCle", motCle);
            req.setAttribute("tri", tri);

            String flash = (String) req.getSession()
                    .getAttribute("flash");

            if (flash != null) {
                req.setAttribute("flash", flash);
                req.getSession().removeAttribute("flash");
            }

            req.getRequestDispatcher(
                    "/WEB-INF/views/produits/list.jsp"
            ).forward(req, resp);

        } else if ("new".equals(action)) {

            req.setAttribute("produit", new Produit());

            req.getRequestDispatcher(
                    "/WEB-INF/views/produits/form.jsp"
            ).forward(req, resp);

        } else if ("edit".equals(action)) {

            try {
                long id = Long.parseLong(req.getParameter("id"));

                Produit p = catalogueService.trouver(id).orElse(null);

                if (p == null) {
                    resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                    return;
                }

                req.setAttribute("produit", p);

                req.getRequestDispatcher(
                        "/WEB-INF/views/produits/form.jsp"
                ).forward(req, resp);

            } catch (NumberFormatException e) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            }

        } else {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req,
                          HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");

        String action = req.getParameter("action");

        if ("delete".equals(action)) {

            try {
                long id = Long.parseLong(req.getParameter("id"));

                Produit p = catalogueService.trouver(id).orElse(null);

                if (p == null) {
                    resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                    return;
                }

                try {
                    catalogueService.supprimer(id);

                    req.getSession().setAttribute(
                            "flash",
                            "Produit \"" + p.getNom() + "\" supprimé."
                    );

                } catch (RegleMetierException e) {

                    req.getSession().setAttribute(
                            "flash",
                            e.getMessage()
                    );
                }

                resp.sendRedirect(req.getContextPath() + "/produits");
                return;

            } catch (NumberFormatException e) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
        }

        String idStr = req.getParameter("id");
        String nomStr = req.getParameter("nom");
        String descriptionStr = req.getParameter("description");
        String prixStr = req.getParameter("prix");
        String stockStr = req.getParameter("stock");

        if (nomStr == null) nomStr = "";
        if (descriptionStr == null) descriptionStr = "";
        if (prixStr == null) prixStr = "";
        if (stockStr == null) stockStr = "";

        Long id = null;

        if (idStr != null && !idStr.trim().isEmpty()) {
            try {
                id = Long.parseLong(idStr);

                if (!catalogueService.trouver(id).isPresent()) {
                    resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                    return;
                }

            } catch (NumberFormatException e) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
        }

        Map<String, String> erreurs = new HashMap<>();

        String nom = nomStr.trim();
        prixStr = prixStr.trim();
        stockStr = stockStr.trim();

        if (nom.length() < 2 || nom.length() > 50) {
            erreurs.put("nom",
                    "Le nom doit contenir entre 2 et 50 caractères");
        }

        if (descriptionStr.length() > 255) {
            erreurs.put("description",
                    "La description ne doit pas dépasser 255 caractères");
        }

        BigDecimal prix = null;

        try {
            if (prixStr.isEmpty()) {
                erreurs.put("prix", "Le prix est obligatoire");
            } else {
                prix = new BigDecimal(prixStr);

                if (prix.compareTo(BigDecimal.ZERO) <= 0) {
                    erreurs.put("prix", "Le prix doit être positif");
                }
            }

        } catch (NumberFormatException e) {
            erreurs.put("prix",
                    "Le prix doit être un nombre décimal");
        }

        int stock = 0;

        if (!stockStr.isEmpty()) {
            try {
                stock = Integer.parseInt(stockStr);

                if (stock < 0) {
                    erreurs.put("stock",
                            "Le stock doit être supérieur ou égal à 0");
                }

            } catch (NumberFormatException e) {
                erreurs.put("stock",
                        "Le stock doit être un nombre entier");
            }
        }

        Produit produit = new Produit(
                id,
                nom,
                descriptionStr.trim(),
                prix,
                stock
        );
        if (!erreurs.isEmpty()) {

            req.setAttribute("erreurs", erreurs);
            req.setAttribute("produit", produit);

            req.getRequestDispatcher(
                    "/WEB-INF/views/produits/form.jsp"
            ).forward(req, resp);

            return;
        }

        try {
            catalogueService.enregistrer(produit);

        } catch (RegleMetierException e) {

            req.setAttribute("erreur", e.getMessage());
            req.setAttribute("produit", produit);

            req.getRequestDispatcher(
                    "/WEB-INF/views/produits/form.jsp"
            ).forward(req, resp);

            return;
        }

        String message;

        if (id == null) {
            message = "Produit : " + nom + " ajouté";
        } else {
            message = "Produit : " + nom + " modifié";
        }

        req.getSession().setAttribute("flash", message);

        resp.sendRedirect(req.getContextPath() + "/produits");
    }
}
