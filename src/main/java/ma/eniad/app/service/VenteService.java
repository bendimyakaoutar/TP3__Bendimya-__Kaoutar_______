
package ma.eniad.app.service;

import jakarta.ejb.Stateless;
import jakarta.inject.Inject;

import ma.eniad.app.dao.ProduitDao;
import ma.eniad.app.dao.VenteDao;

@Stateless
public class VenteService {

    @Inject
    private ProduitDao produitDao;

    @Inject
    private VenteDao venteDao;

    public void vendre(long produitId, int quantite) {

        if (quantite <= 0) {
            throw new RegleMetierException(
                "La quantité doit être supérieure à zéro."
            );
        }

        boolean stockDiminue =
            produitDao.diminuerStock(produitId, quantite);

        if (!stockDiminue) {
            throw new StockInsuffisantException(
                "Stock insuffisant pour ce produit."
            );
        }

        venteDao.enregistrer(produitId, quantite);
    }
}
