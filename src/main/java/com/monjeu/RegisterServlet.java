package com.monjeu;

import java.io.IOException;
import java.sql.*;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/RegisterServlet")
public class RegisterServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Récupération des champs
        String nom = request.getParameter("nom");
        String prenom = request.getParameter("prenom");
        int age = Integer.parseInt(request.getParameter("age"));
        String login = request.getParameter("login");
        String motdepasse = request.getParameter("motdepasse");

        try {
            Class.forName("org.mariadb.jdbc.Driver"); // ou "org.mariadb.jdbc.Driver"
            Connection con = DriverManager.getConnection(
                    "jdbc:mariadb://localhost:3306/jeu?useSSL=false",
                    "jeu", "java123"
            );

            // Vérifie si le login existe déjà
            String checkQuery = "SELECT COUNT(*) FROM comptes WHERE Login = ?";
            PreparedStatement checkStmt = con.prepareStatement(checkQuery);
            checkStmt.setString(1, login);
            ResultSet rs = checkStmt.executeQuery();
            rs.next();

            if (rs.getInt(1) > 0) {
                // Login déjà utilisé
                response.getWriter().println("<p style='color:red;'>Login déjà utilisé. <a href='register.html'>Réessayer</a></p>");
                return;
            }

            // Insertion du nouveau joueur
            String insertQuery = "INSERT INTO comptes (Nom, Prenom, Age, Login, Motdepasse) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement insertStmt = con.prepareStatement(insertQuery);
            insertStmt.setString(1, nom);
            insertStmt.setString(2, prenom);
            insertStmt.setInt(3, age);
            insertStmt.setString(4, login);
            insertStmt.setString(5, motdepasse);
            insertStmt.executeUpdate();

            con.close();

            // Succès : rediriger vers login.html
            response.sendRedirect("login.html");

        } catch (Exception e) {
            e.printStackTrace();
            response.getWriter().println("<p style='color:red;'>Erreur serveur : " + e.getMessage() + "</p>");
        }
    }
}
