
package ma.eniad.app.dao;

import ma.eniad.app.dao.FabriqueConnexion;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class VenteDaoJdbc implements VenteDao {

    @Override
    public void vendre(long produitId, int quantite) {

        String updateStock = "UPDATE produit SET stock = stock - ? WHERE id = ? AND stock >= ?";

        String selectPrix = "SELECT prix FROM produit WHERE id = ?";

        String insertVente = "INSERT INTO vente(produit_id, quantite, prix_unitaire)VALUES (?, ?, ?)";

        try (Connection cn = FabriqueConnexion.getConnection()) {

            cn.setAutoCommit(false);

            try {
                try (PreparedStatement ps =
                         cn.prepareStatement(updateStock)) {

                    ps.setInt(1, quantite);
                    ps.setLong(2, produitId);
                    ps.setInt(3, quantite);

                    int lignes = ps.executeUpdate();

                    if (lignes == 0) {
                        throw new StockInsuffisantException(
                            "Stock insuffisant ou produit inexistant."
                        );
                    }
                }

                java.math.BigDecimal prix;

                try (PreparedStatement ps =
                         cn.prepareStatement(selectPrix)) {

                    ps.setLong(1, produitId);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                        	throw new DonneesException("Produit introuvable.");
                        }

                        prix = rs.getBigDecimal("prix");
                    }
                }

                try (PreparedStatement ps =
                         cn.prepareStatement(insertVente)) {

                    ps.setLong(1, produitId);
                    ps.setInt(2, quantite);
                    ps.setBigDecimal(3, prix);

                    ps.executeUpdate();
                }

                cn.commit();

            } catch (StockInsuffisantException e) {

                rollback(cn);
                throw e;

            } catch (SQLException e) {

                rollback(cn);

                throw new DonneesException(
                    "Erreur lors de l'enregistrement de la vente", e
                );

            } catch (RuntimeException e) {

                rollback(cn);
                throw e;
            }

        } catch (SQLException e) {

            throw new DonneesException(
                "Erreur de connexion ou de transaction", e
            );
        }
    }

    private void rollback(Connection cn) {
        try {
            cn.rollback();
        } catch (SQLException e) {
            throw new DonneesException(
                "Erreur lors de l'annulation de la transaction", e
            );
        }
    }
}
