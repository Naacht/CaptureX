<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.Map" %>
<%@page import="java.util.HashMap" %>
<!DOCTYPE html>
<html>
<head>
    <title>Capturez Monsieur X !</title>
    <link rel="stylesheet" type="text/css" href="css/game.css">
</head>
<body>
    <div class="game-container">
        <h1>Capturez Monsieur X !</h1>

        <a href="${pageContext.request.contextPath}/menu.jsp" class="back-link">Retour à l'accueil</a>

        <!-- Section upload -->
        <div class="upload-section">
            <h3>Charger une carte personnalisée</h3>
            <form action="${pageContext.request.contextPath}/GameServlet" method="POST" enctype="multipart/form-data">
                <div style="margin-bottom: 10px;">
                    <input type="file" name="fichierCarte" accept=".csv" required>
                </div>
                <div>
                    <button type="submit" class="upload-btn">Charger la carte</button>
                </div>
            </form>
            <% if (request.getAttribute("messageUpload") != null && 
                  !((String)request.getAttribute("messageUpload")).contains("Félicitations") && 
                  !((String)request.getAttribute("messageUpload")).contains("Partie terminée")) { %>
                <p style="color: green; margin-top: 10px;"><%= request.getAttribute("messageUpload") %></p>
            <% } %>
            <% if (request.getAttribute("erreurUpload") != null) { %>
                <p style="color: red; margin-top: 10px;"><%= request.getAttribute("erreurUpload") %></p>
            <% } %>
        </div>

        <div class="upload-section">
            <h3>Recommencer la partie</h3>
            <form action="${pageContext.request.contextPath}/GameServlet" method="POST">
                <input type="submit" name="recommencer" value="Recommencer la partie" class="upload-btn">
            </form>
        </div>

        <!-- Affichage du tour actuel -->
        <div class="tour-info">
            <h2>Tour ${tourActuel != null ? tourActuel : 0} / 20</h2>
            <% if (Boolean.TRUE.equals(request.getAttribute("partieTerminee"))) { %>
                <p class="partie-terminee">PARTIE TERMINÉE</p>
            <% } %>
        </div>

        <%
            // Récupération des attributs
            int[][] carte = (int[][]) request.getAttribute("carte");
            int[] monsieurX = (int[]) request.getAttribute("monsieurX");
            Map<String, int[]> joueurs = (Map<String, int[]>) request.getAttribute("joueurs");

            // Valeurs par défaut
            if (carte == null) carte = new int[10][10];
            if (monsieurX == null) monsieurX = new int[]{0, 0};
            if (joueurs == null) joueurs = new HashMap<>();

            int rows = carte.length;
            int cols = carte[0].length;
        %>

        <table>
            <!-- En-tête des colonnes -->
            <tr>
                <td></td>
                <% for (int x = 0; x < cols; x++) { %>
                    <td><strong><%= x + 1 %></strong></td>
                <% } %>
            </tr>

            <% for (int y = 0; y < rows; y++) { %>
                <tr>
                    <td><strong><%= y + 1 %></strong></td>

                    <% for (int x = 0; x < cols; x++) {
                        String classes = "";
                        String content = "&nbsp;";

                        if (carte[y][x] == 1) classes = "obstacle";

                        if (x == monsieurX[0] && y == monsieurX[1]) {
                            classes = classes.isEmpty() ? "monsieurX" : classes + " monsieurX";
                            content = "X";
                        } else {
                            for (Map.Entry<String, int[]> entry : joueurs.entrySet()) {
                                if (entry.getValue()[0] == x && entry.getValue()[1] == y) {
                                    classes = classes.isEmpty() ? "joueur" + entry.getKey() : classes + " joueur" + entry.getKey();
                                    content = entry.getKey();
                                    break;
                                }
                            }
                        }
                    %>
                        <td class="<%= classes %>"><%= content %></td>
                    <% } %>
                </tr>
            <% } %>
        </table>
        
                <!-- Section résultat -->
        <% if (Boolean.TRUE.equals(request.getAttribute("partieTerminee"))) { %>
            <div class="resultat-section">
                <% if (request.getAttribute("messageUpload") != null) { %>
                    <% String message = (String) request.getAttribute("messageUpload"); %>
                    <% if (message.contains("Félicitations")) { %>
                        <div class="victoire-message">
                            <%= message %>
                        </div>
                    <% } else { %>
                        <div class="defaite-message">
                            <%= message %>
                        </div>
                    <% } %>
                <% } %>
            </div>
        <% } %>

        <!-- Formulaire de déplacement -->
        <div class="upload-section <%= Boolean.TRUE.equals(request.getAttribute("partieTerminee")) ? "disabled-form" : "" %>">
            <h3>Déplacer un joueur</h3>
            <% if (Boolean.TRUE.equals(request.getAttribute("partieTerminee"))) { %>
                <p>La partie est terminée. Cliquez sur "Recommencer la partie" pour rejouer.</p>
            <% } else { %>
                <form action="${pageContext.request.contextPath}/GameServlet" method="POST">
                    <label>Choisir le joueur :</label><br>
                    <div class="radio-group" style="margin: 10px 0;">
                        <div>
                            <input type="radio" id="joueurA" name="joueur" value="A" checked>
                            <label for="joueurA" class="joueurA-label">Joueur A</label>
                        </div>
                        <div>
                            <input type="radio" id="joueurB" name="joueur" value="B">
                            <label for="joueurB" class="joueurB-label">Joueur B</label>
                        </div>
                        <div>
                            <input type="radio" id="joueurC" name="joueur" value="C">
                            <label for="joueurC" class="joueurC-label">Joueur C</label>
                        </div>
                        <div>
                            <input type="radio" id="joueurD" name="joueur" value="D">
                            <label for="joueurD" class="joueurD-label">Joueur D</label>
                        </div>
                    </div>

                    <label>Direction :</label><br>
                    <div class="radio-group" style="margin: 10px 0;">
                        <div>
                            <input type="radio" id="haut" name="direction" value="haut">
                            <label for="haut">Haut</label>
                        </div>
                        <div>
                            <input type="radio" id="bas" name="direction" value="bas">
                            <label for="bas">Bas</label>
                        </div>
                        <div>
                            <input type="radio" id="gauche" name="direction" value="gauche">
                            <label for="gauche">Gauche</label>
                        </div>
                        <div>
                            <input type="radio" id="droite" name="direction" value="droite" checked>
                            <label for="droite">Droite</label>
                        </div>
                    </div>

                    <input type="submit" value="Déplacer" style="margin-top: 10px;">
                </form>
            <% } %>
        </div>
    </div>
</body>
</html>
