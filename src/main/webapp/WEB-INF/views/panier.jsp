<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ include file="/WEB-INF/views/header.jsp" %>



<h1>Mon panier</h1>

<c:if test="${not empty flash}">
    <p><strong>${flash}</strong></p>
</c:if>

<c:choose>
    <c:when test="${empty lignes}">
        <p>Votre panier est vide.</p>
    </c:when>

    <c:otherwise>
        <table border="1" cellpadding="10">
            <tr>
                <th>Produit</th>
                <th>Prix</th>
                <th>Quantité</th>
                <th>Sous-total</th>
                <th>Action</th>
            </tr>

            <c:forEach var="ligne" items="${lignes}">
                <tr>
                    <td>${ligne.produit.nom}</td>
                    <td>${ligne.produit.prix}</td>
                    <td>${ligne.quantite}</td>
                    <td>${ligne.sousTotal}</td>
                    <td>
                        <form action="panier" method="post">
                            <input type="hidden" name="action" value="retirer">
                            <input type="hidden" name="produitId"
                                   value="${ligne.produit.id}">
                            <button type="submit">Retirer</button>
                        </form>
                    </td>
                </tr>
            </c:forEach>
        </table>

        <h3>Total : ${total} DH</h3>

        <form action="panier" method="post">
            <input type="hidden" name="action" value="commander">
            <button type="submit">Commander</button>
        </form>
    </c:otherwise>
</c:choose>

<br>

<a href="produits">Continuer les achats</a>

