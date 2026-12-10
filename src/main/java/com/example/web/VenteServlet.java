
package com.example.web;

import ma.eniad.app.dao.VenteDao;
import ma.eniad.app.dao.StockInsuffisantException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/ventes")
public class VenteServlet extends HttpServlet {

    private VenteDao venteDao;

    @Override
    public void init() {
        venteDao = (VenteDao) getServletContext()
                .getAttribute("venteDao");
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        try {

            long produitId = Long.parseLong(
                request.getParameter("produitId")
            );

            int quantite = Integer.parseInt(
                request.getParameter("quantite")
            );

            if (produitId <= 0 || quantite <= 0) {
                throw new IllegalArgumentException();
            }

            venteDao.vendre(produitId, quantite);

            request.getSession().setAttribute(
                "flash",
                "Vente effectuée avec succès !"
            );

        } catch (StockInsuffisantException e) {

            request.getSession().setAttribute(
                "flash",
                e.getMessage()
            );

        } catch (IllegalArgumentException e) {

            request.getSession().setAttribute(
                "flash",
                "Quantité ou identifiant invalide."
            );
        }

        response.sendRedirect(
            request.getContextPath() + "/produits"
        );
    }
}
