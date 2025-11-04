<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>

<%
    if (session.getAttribute("prenom") == null || session.getAttribute("estMajeur") == null) {
        response.sendRedirect("login.html");
        return;
    }
    request.setAttribute("prenom", session.getAttribute("prenom"));
    request.setAttribute("estMajeur", session.getAttribute("estMajeur"));
%>

<!DOCTYPE html>
<html>
<head>
    <title>Menu</title>
    <link rel="stylesheet" type="text/css" href="css/menu.css">
</head>
<body>
    <div class="menu-container">
        <h1>Bonjour ${prenom} !</h1>

        <div class="message">
            ${estMajeur ? "Vous êtes autorisé à jouer." : "Vous êtes mineur, accès refusé."}
        </div>

        <c:if test="${estMajeur}">
            <a href="GameServlet" class="btn-jeu">Commencer une nouvelle partie</a>
        </c:if>

        <p><a href="login.html">Retour à la connexion</a></p>
    </div>
</body>
</html>
