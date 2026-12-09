<%@ page contentType="text/html; charset=UTF-8" isErrorPage="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html>
<head><meta charset="UTF-8"><title>Erreur</title>
  <%@ include file="/WEB-INF/views/header.jsp" %>
</head>
<body class="${bodyClass}">
  <h1>Service temporairement indisponible</h1>
  <p style="color:red">Une erreur est survenue lors de l'accès à la base de données.
     Veuillez réessayer dans quelques instants.</p>
  <p><a href="${ctx}/produits">Réessayer</a> | <a href="${ctx}/dashboard">Tableau de bord</a></p>
</body>
</html>
