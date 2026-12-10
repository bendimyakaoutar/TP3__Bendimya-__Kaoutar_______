
package com.example.web;

import java.io.IOException;

import javax.naming.InitialContext;
import javax.naming.NamingException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import ma.eniad.app.service.PanierService;

@WebServlet("/panier")
public class PanierServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private PanierService obtenirPanier(HttpSession session)
            throws NamingException {

        PanierService panier =
            (PanierService) session.getAttribute("panier");

        if (panier == null) {
            InitialContext context = new InitialContext();

            try {
                panier = (PanierService)
                    context.lookup("java:module/PanierService");
            } finally {
                context.close();
            }

            session.setAttribute("panier", panier);
        }

        return panier;
    }

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession();

        try {
            PanierService panier = obtenirPanier(session);

            request.setAttribute("lignes", panier.getLignes());
            request.setAttribute("total", panier.getTotal());

        } catch (NamingException e) {
            throw new ServletException(e);
        }

        String flash = (String) session.getAttribute("flash");

        request.setAttribute("flash", flash);
        session.removeAttribute("flash");

        request.getRequestDispatcher("/panier.jsp")
               .forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession();

        String action = request.getParameter("action");

        try {
            PanierService panier = obtenirPanier(session);

            if ("ajouter".equals(action)) {

                long produitId = Long.parseLong(
                    request.getParameter("produitId"));

                int quantite = Integer.parseInt(
                    request.getParameter("quantite"));

                panier.ajouter(produitId, quantite);

                session.setAttribute("flash",
                    "Produit ajouté au panier.");

            } else if ("retirer".equals(action)) {

                long produitId = Long.parseLong(
                    request.getParameter("produitId"));

                panier.retirer(produitId);

                session.setAttribute("flash",
                    "Produit retiré du panier.");

            } else if ("commander".equals(action)) {

                panier.commander();

                session.removeAttribute("panier");

                session.setAttribute("flash",
                    "Commande effectuée avec succès.");
            }

        } catch (NamingException e) {
            throw new ServletException(e);

        } catch (RuntimeException e) {
            session.setAttribute("flash", e.getMessage());
        }

        response.sendRedirect(
            request.getContextPath() + "/panier");
    }
}
