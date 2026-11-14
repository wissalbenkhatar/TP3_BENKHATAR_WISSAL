<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html>
<head><meta charset="UTF-8"><title>Connexion</title>
  <%@ include file="/WEB-INF/views/header.jsp" %>
</head>
<body class="${bodyClass}">
  <h1>Bienvenue <em><c:out value="${user}"/></em></h1>
  <ul>
    <li><a href="${ctx}/cookies?action=set">Thème sombre</a></li>
    <li><a href="${ctx}/cookies?action=clear">Thème clair</a></li>
    <li><a href="${ctx}/produits">Gestion des produits</a></li>
    <li><a href="${ctx}/logout">Déconnexion</a></li>
  </ul>
</body>
</html>