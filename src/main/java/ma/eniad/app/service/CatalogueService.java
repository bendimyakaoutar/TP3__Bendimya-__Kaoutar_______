
package ma.eniad.app.service;

import java.util.List;
import java.util.Optional;

import jakarta.ejb.Stateless;
import jakarta.inject.Inject;

import ma.eniad.app.dao.ProduitDao;
import ma.eniad.app.dao.VenteDao;
import com.example.model.Produit;

@Stateless
public class CatalogueService {

    @Inject
    private ProduitDao produitDao;

    @Inject
    private VenteDao venteDao;

    public List<Produit> lister(String motCle, String tri) {
        return produitDao.rechercher(motCle, tri);
    }

    public Optional<Produit> trouver(long id) {
        return produitDao.trouverParId(id);
    }

    public Produit enregistrer(Produit produit) {

        if (produit.getId() == null) {
            return produitDao.creer(produit);
        } else {
            produitDao.modifier(produit);
            return produit;
        }
    }

    public void supprimer(long id) {

        Optional<Produit> produit = produitDao.trouverParId(id);

        if (produit.isEmpty()) {
            throw new RegleMetierException(
                "Produit introuvable : " + id
            );
        }

        if (venteDao.compterPourProduit(id) > 0) {
            throw new RegleMetierException(
                "Impossible de supprimer ce produit : il a déjà été vendu."
            );
        }

        produitDao.supprimer(id);
    }
}
