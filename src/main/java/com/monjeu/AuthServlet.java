package com.monjeu;

import java.io.IOException;
import java.sql.*;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/AuthServlet")
public class AuthServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String login = request.getParameter("login");
        String password = request.getParameter("password");

        try {
            Class.forName("org.mariadb.jdbc.Driver");
            String url = "jdbc:mariadb://localhost:3306/jeu";
            Connection con = DriverManager.getConnection(url, "jeu", "java123");

            String sql = "SELECT * FROM comptes WHERE Login = ? AND Motdepasse = ?";
            PreparedStatement stmt = con.prepareStatement(sql);
            stmt.setString(1, login);
            stmt.setString(2, password);

            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                String prenom = rs.getString("Prenom");
                int age = rs.getInt("Age");

                request.getSession().setAttribute("prenom", prenom);
                request.getSession().setAttribute("estMajeur", age >= 18);

                request.getRequestDispatcher("menu.jsp").forward(request, response);
            } else {
                request.setAttribute("erreur", "Login ou mot de passe incorrect.");
                request.getRequestDispatcher("login.html").forward(request, response);
            }

            rs.close();
            stmt.close();
            con.close();

        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("erreur", "Erreur serveur : " + e.getMessage());
            request.getRequestDispatcher("login.html").forward(request, response);
        }
    }
}