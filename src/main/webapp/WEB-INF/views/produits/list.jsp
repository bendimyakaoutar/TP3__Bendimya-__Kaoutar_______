<%@ page contentType="text/html;charset=UTF-8" %>

<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<%@ include file="/WEB-INF/views/header.jsp" %>

<c:set var="ctx" value="${pageContext.request.contextPath}"/>

<h1>Catalogue de produits</h1>

<c:if test="${not empty flash}">
    <p style="color:green;"><c:out value="${flash}"/></p>
</c:if>

<a href="${ctx}/produits?action=new">Ajouter un produit</a>

<form method="get" action="${ctx}/produits">

    <input type="text"
           name="motCle"
           placeholder="Rechercher par nom..."
           value="<c:out value='${param.motCle}'/>">

    <select name="tri">

        <option value="nom"
            ${empty param.tri || param.tri == 'nom' ? 'selected' : ''}>
            Nom (A-Z)
        </option>

        <option value="prix"
            ${param.tri == 'prix' ? 'selected' : ''}>
            Prix croissant
        </option>

        <option value="prix_desc"
            ${param.tri == 'prix_desc' ? 'selected' : ''}>
            Prix décroissant
        </option>

        <option value="stock"
            ${param.tri == 'stock' ? 'selected' : ''}>
            Stock
        </option>

    </select>

    <button type="submit">Rechercher</button>

</form>

<c:if test="${empty produits}">
    <p>Aucun produit</p>
</c:if>

<table>

    <tr>
        <th>Nom</th>
        <th>Description</th>
        <th>Prix</th>
        <th>Stock</th>
        <th>Actions</th>
		<th>Vendre</th>
		<th>Panier</th>
    </tr>

    <c:forEach var="p" items="${produits}">

        <tr>

            <td><c:out value="${p.nom}"/></td>

            <td><c:out value="${p.description}"/></td>

            <td>
                <fmt:formatNumber value="${p.prix}"
                                  minFractionDigits="2"
                                  maxFractionDigits="2"/>
            </td>

            <td>
                <c:choose>

                    <c:when test="${p.stock == 0}">
                        <span style="color:red;">
                            ${p.stock}
                        </span>
                    </c:when>

                    <c:otherwise>
                        ${p.stock}
                    </c:otherwise>

                </c:choose>
            </td>

            <td>

                <a href="${ctx}/produits?action=edit&id=${p.id}">
                    Éditer
                </a>

                <form method="post"
                      action="${ctx}/produits"
                      onsubmit="return confirm('Voulez-vous vraiment supprimer ce produit ?');">

                    <input type="hidden" name="action" value="delete">
                    <input type="hidden" name="id" value="${p.id}">

                    <button type="submit">Supprimer</button>

                </form>

            </td>
			
			<td>
			    <form method="post" action="${ctx}/ventes">

			        <input type="hidden"
			               name="produitId"
			               value="${p.id}">

			        <input type="number"
			               name="quantite"
			               min="1"
			               max="${p.stock}"
			               value="1"
			               required
			               ${p.stock == 0 ? 'disabled' : ''}>

			        <button type="submit"
			                ${p.stock == 0 ? 'disabled' : ''}>
			            Vendre
			        </button>

			    </form>
			</td>
			<td>
			    <form method="post" action="${ctx}/panier">

			        <input type="hidden" name="action" value="ajouter">

			        <input type="hidden" name="produitId" value="${p.id}">

			        <input type="number"
			               name="quantite"
			               min="1"
			               max="${p.stock}"
			               value="1"
			               required
			               ${p.stock == 0 ? 'disabled' : ''}>

			        <button type="submit" ${p.stock == 0 ? 'disabled' : ''}>
			            Au panier
			        </button>

			    </form>
			</td>

        </tr>
		
    </c:forEach>

</table>

<a href="${ctx}/dashboard">Retour au tableau de bord</a>

</body>
</html>