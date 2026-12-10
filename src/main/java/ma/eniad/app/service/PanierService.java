
package ma.eniad.app.service;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import jakarta.ejb.Remove;
import jakarta.ejb.Stateful;
import jakarta.ejb.TransactionAttribute;
import jakarta.ejb.TransactionAttributeType;
import jakarta.inject.Inject;

import com.example.model.Produit;

import ma.eniad.app.dao.ProduitDao;

@Stateful
public class PanierService implements Serializable {

    private static final long serialVersionUID = 1L;

    @Inject
    private ProduitDao produitDao;

    @Inject
    private VenteService venteService;

    private final List<LignePanier> lignes = new ArrayList<>();
    public void ajouter(long produitId, int quantite) {

        if (quantite <= 0) {
            throw new RegleMetierException(
                "La quantité doit être supérieure à zéro."
            );
        }

        Optional<Produit> resultat =
                produitDao.trouverParId(produitId);

        if (resultat.isEmpty()) {
            throw new RegleMetierException(
                "Produit introuvable : " + produitId
            );
        }

        Produit produit = resultat.get();

        for (LignePanier ligne : lignes) {
            if (ligne.getProduit().getId().equals(produitId)) {
                ligne.ajouterQuantite(quantite);
                return;
            }
        }

        lignes.add(new LignePanier(produit, quantite));
    }

    public void retirer(long produitId) {

        lignes.removeIf(ligne ->
            ligne.getProduit().getId().equals(produitId)
        );
    }

    public List<LignePanier> getLignes() {
        return new ArrayList<>(lignes);
    }
    public BigDecimal getTotal() {

        BigDecimal total = BigDecimal.ZERO;

        for (LignePanier ligne : lignes) {
            total = total.add(ligne.getSousTotal());
        }

        return total;
    }

    @Remove(retainIfException = true)
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public void commander() {

        if (lignes.isEmpty()) {
            throw new RegleMetierException(
                "Le panier est vide."
            );
        }

        for (LignePanier ligne : lignes) {
            venteService.vendre(
                ligne.getProduit().getId(),
                ligne.getQuantite()
            );
        }
    }
}
