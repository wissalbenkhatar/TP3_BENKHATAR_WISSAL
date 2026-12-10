<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html><html><head><meta charset="UTF-8"><title>Mon panier</title><%@ include file="/WEB-INF/views/header.jsp" %></head>
<body class="${bodyClass}">
<h1>Mon panier</h1>
<c:if test="${not empty sessionScope.flash}"><p style="color:green"><c:out value="${sessionScope.flash}"/></p><c:remove var="flash" scope="session"/></c:if>
<c:if test="${not empty sessionScope.flashErreur}"><p style="color:red"><c:out value="${sessionScope.flashErreur}"/></p><c:remove var="flashErreur" scope="session"/></c:if>
<c:choose><c:when test="${empty lignes}"><p>Votre panier est vide.</p></c:when><c:otherwise>
<table border="1" cellpadding="6"><tr><th>Produit</th><th>Prix unitaire</th><th>Quantité</th><th>Sous-total</th><th>Action</th></tr>
<c:forEach var="ligne" items="${lignes}"><tr>
<td><c:out value="${ligne.produit.nom}"/></td><td><fmt:formatNumber value="${ligne.produit.prix}" minFractionDigits="2"/></td><td>${ligne.quantite}</td><td><fmt:formatNumber value="${ligne.sousTotal}" minFractionDigits="2"/></td>
<td><form method="post" action="${ctx}/panier"><input type="hidden" name="action" value="retirer"><input type="hidden" name="produitId" value="${ligne.produit.id}"><button type="submit">Retirer</button></form></td>
</tr></c:forEach></table>
<p><strong>Total : <fmt:formatNumber value="${total}" minFractionDigits="2"/> DH</strong></p>
<form method="post" action="${ctx}/panier"><input type="hidden" name="action" value="commander"><button type="submit">Commander</button></form>
</c:otherwise></c:choose>
<p><a href="${ctx}/produits">Continuer mes achats</a></p>
</body></html>
