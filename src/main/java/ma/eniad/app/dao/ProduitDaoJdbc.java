package ma.eniad.app.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.example.model.Produit;

import jakarta.annotation.Resource;
import jakarta.enterprise.context.ApplicationScoped;
import javax.sql.DataSource;

@ApplicationScoped
public class ProduitDaoJdbc implements ProduitDao {

    @Resource(name = "jdbc/boutique")
    private DataSource dataSource;

    private static final String COLONNES =
            "id, nom, description, prix, stock";

    private Produit versProduit(ResultSet rs)
            throws SQLException {

        return new Produit(
            rs.getLong("id"),
            rs.getString("nom"),
            rs.getString("description"),
            rs.getBigDecimal("prix"),
            rs.getInt("stock")
        );
    }

    @Override
    public List<Produit> trouverTous() {

        String sql = "SELECT " + COLONNES +
                     " FROM produit ORDER BY id";

        List<Produit> produits = new ArrayList<>();

        try (Connection cnx = dataSource.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                produits.add(versProduit(rs));
            }

            return produits;

        } catch (SQLException e) {
            throw new DonneesException(
                "Erreur lors de la récupération des produits", e
            );
        }
    }

    @Override
    public List<Produit> rechercher(String motCle, String tri) {

        String colonneTri;

        switch (tri == null ? "nom" : tri) {
            case "prix":
                colonneTri = "prix ASC";
                break;

            case "prix_desc":
                colonneTri = "prix DESC";
                break;

            case "stock":
                colonneTri = "stock ASC";
                break;

            case "nom":
            default:
                colonneTri = "nom ASC";
                break;
        }

        String sql = "SELECT " + COLONNES +
                     " FROM produit " +
                     "WHERE nom LIKE ? " +
                     "ORDER BY " + colonneTri;

        List<Produit> produits = new ArrayList<>();

        try (Connection cnx = dataSource.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {

            String recherche =
                (motCle == null || motCle.trim().isEmpty())
                ? "%"
                : "%" + motCle.trim() + "%";

            ps.setString(1, recherche);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    produits.add(versProduit(rs));
                }
            }

            return produits;

        } catch (SQLException e) {
            throw new DonneesException(
                "Erreur lors de la recherche des produits", e
            );
        }
    }

    @Override
    public Optional<Produit> trouverParId(long id) {

        String sql = "SELECT " + COLONNES +
                     " FROM produit WHERE id = ?";

        try (Connection cnx = dataSource.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {

            ps.setLong(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(versProduit(rs));
                }

                return Optional.empty();
            }

        } catch (SQLException e) {
            throw new DonneesException(
                "Erreur lors de la recherche du produit", e
            );
        }
    }

    @Override
    public Produit creer(Produit produit) {

        String sql =
            "INSERT INTO produit (nom, description, prix, stock) " +
            "VALUES (?, ?, ?, ?)";

        try (Connection cnx = dataSource.getConnection();
             PreparedStatement ps = cnx.prepareStatement(
                 sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, produit.getNom());
            ps.setString(2, produit.getDescription());
            ps.setBigDecimal(3, produit.getPrix());
            ps.setInt(4, produit.getStock());

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    produit.setId(rs.getLong(1));
                } else {
                    throw new SQLException(
                        "Identifiant généré introuvable"
                    );
                }
            }

            return produit;

        } catch (SQLException e) {
            throw new DonneesException(
                "Erreur lors de la création du produit", e
            );
        }
    }

    @Override
    public void modifier(Produit produit) {

        String sql =
            "UPDATE produit SET nom = ?, description = ?, " +
            "prix = ?, stock = ? WHERE id = ?";

        try (Connection cnx = dataSource.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {

            ps.setString(1, produit.getNom());
            ps.setString(2, produit.getDescription());
            ps.setBigDecimal(3, produit.getPrix());
            ps.setInt(4, produit.getStock());
            ps.setLong(5, produit.getId());

            ps.executeUpdate();

        } catch (SQLException e) {
            throw new DonneesException(
                "Erreur lors de la modification du produit", e
            );
        }
    }

    @Override
    public void supprimer(long id) {

        String sql = "DELETE FROM produit WHERE id = ?";

        try (Connection cnx = dataSource.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {

            ps.setLong(1, id);
            ps.executeUpdate();

        } catch (SQLException e) {

            if (e.getErrorCode() == 1451) {
                throw new ContrainteException(
                    "Impossible de supprimer ce produit : " +
                    "il possède déjà des ventes.", e
                );
            }

            throw new DonneesException(
                "Erreur lors de la suppression du produit", e
            );
        }
    }

    @Override
    public boolean diminuerStock(long id, int quantite) {

        String sql =
            "UPDATE produit SET stock = stock - ? " +
            "WHERE id = ? AND stock >= ?";

        try (Connection cnx = dataSource.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {

            ps.setInt(1, quantite);
            ps.setLong(2, id);
            ps.setInt(3, quantite);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DonneesException(
                "Erreur lors de la diminution du stock", e
            );
        }
    }
}