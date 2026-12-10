Question 1 : 
On utilise forward lorsque le login echoue pour conserver toute la requete( ne pas perdre le nom de l'utilisateur par exemple) sans changer l'url. 
Alors qu'on utilise senRedirect quand il reussit pour changer l'url et rediriger vers une autre page.

Question 2 :
Si doPost() fait un forward vers la liste, lorque l'utilisateur appuie sur F5, le navigateur peut envoyer la derniere requete, d'ou le risque d'avoir le meme produit plusieurs fois.
Si doPost() fait un redirect vers la liste, lorque l'utilisateur appuie sur F5, le navigateur repete juste la requete get, donc le produit est enregistré une fois.
Le mecanisme s'appele le PRG(post,redirect,get)

Question 3 :
Avec`${produit.nom}` le contenu s'affiche directement sans echappement automatique et on peut l'executer.
Avec `<c:out value="${produit.nom}"/>` le script s'affiche comme un text et ne sera pas execute.
Il est préferable d'utiliser `<c:out>` pour eviter les attaques XSS (cross site Scripting)

Question 4 : 
Filtre permet de securise la page en verifiant l'authentification des utilisateurs avant l'accées aux pages protegées, et centralisé les verifications.
Deux autres utilisation : 
-le filtre d'encodage: gere correctement les caractére speciaux et les accents avec UTF-8.
-le filtre de journalisation : enregistrer les requetes http et suivre les activités de l'application



TP 4 : 

Question 1 : 

Les classes modifiées depuis le TP3 : ProduitDAO, AppInitListener, ProduitServlet et list.jsp, on ajouter aussi ProduitDaoMemoire et FabriqueConnexion et DonneesException.
MVC et DAO permettent de changer la base de données sans modifier toute l'application.


Question 2 : 
? remplace uniquement les vleurs pas le nom de column de sql .
On utilise une liste de valuer pour empecher l'injection par le paramétre de tri.
' OR '1'='1 elle permet pas d'affcher tout les produits car le text est traité comme une simple valuer non pas un code sql.


Question 3 : 

le stock (a) avec la transaction si on supprimer setAutoCommit(false) : La diminution du stock sera enregistrée immédiatement, si  l'inseretuion échoue, le stock reste diminué.

le stock (a) avec la transaction si on a setAutoCommit(false) : Si l'insertion échoue, rollback() annule aussi la diminution du stock et le stock reste inchagé.



TP5 : 


Question 1 : 

si ProduitServlet faisait new CatalogueService() au lieu d'utiliser @EJB, l'objet va etre créé manuellement et ne serait pas géré par le conteneur ejb. Donc on utilise ejb pour laisser le contenuer gere le service

Question 2 : 

le commit et roolback sont gere par le conteneur ejb. Les deux DAO partagent la même transaction grâce à la DataSource jta.

Question 3 : 

Sans @ApplicationException, la servlet reçoit généralement une EJBException et sans le  rollback automatique, une commande peut être partiellement enregistrée.

Question 4 : 

On n'injecte pas PanierService avec @EJB dans un champ de PanierServlet car la servelet est partagée entre les utilisateurs, le panier risque d'etre partage avec ejb.


