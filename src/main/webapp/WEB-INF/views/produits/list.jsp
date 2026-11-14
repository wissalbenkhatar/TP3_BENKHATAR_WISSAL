<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html>
<head><meta charset="UTF-8"><title>Connexion</title>
  <%@ include file="/WEB-INF/views/header.jsp" %>
</head>
<body class="${bodyClass}">
  <h1>Catalogue de produits</h1>

  <%-- Message flash : affiché une seule fois, puis retiré de la session --%>
  <c:if test="${not empty sessionScope.flash}">
    <p style="color:green"><c:out value="${sessionScope.flash}"/></p>
    <c:remove var="flash" scope="session"/>
  </c:if>

  <a href="${ctx}/produits?action=new">Ajouter un produit</a>
  <form method="get" action="${ctx}/produits" style="margin:10px 0">
  <input type="text" name="q" placeholder="Rechercher par nom"
         value="<c:out value='${param.q}'/>">
  <button type="submit">Rechercher</button>
  <c:if test="${not empty param.q}">
    <a href="${ctx}/produits">Effacer</a>
  </c:if>
</form>

  <c:if test="${empty produits}">
    <p>Aucun produit.</p>
  </c:if>

  <table border="1" cellpadding="6">
    <tr><th>Nom</th><th>Description</th><th>Prix</th><th>Stock</th><th>Actions</th></tr>
    <c:forEach var="p" items="${produits}">
      <tr>
        <td><c:out value="${p.nom}"/></td>
        <td><c:out value="${p.description}"/></td>
        <td><fmt:formatNumber value="${p.prix}" minFractionDigits="2" maxFractionDigits="2"/></td>
        <td>
          <c:choose>
            <c:when test="${p.stock == 0}"><span style="color:red">${p.stock}</span></c:when>
            <c:otherwise>${p.stock}</c:otherwise>
          </c:choose>
        </td>
        <td>
          <a href="${ctx}/produits?action=edit&id=${p.id}">Éditer</a>
          <form method="post" action="${ctx}/produits?action=delete" style="display:inline"
                onsubmit="return confirm('Supprimer ce produit ?');">
            <input type="hidden" name="id" value="${p.id}">
            <button type="submit">Supprimer</button>
          </form>
        </td>
      </tr>
    </c:forEach>
  </table>

  <p><a href="${ctx}/dashboard">Retour au tableau de bord</a></p>
</body>
</html>