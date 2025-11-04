package com.monjeu;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.*;
import java.io.*;
import java.util.*;
import java.nio.charset.StandardCharsets;

@WebServlet(name = "GameServlet", urlPatterns = {"/GameServlet"})
@MultipartConfig(
    fileSizeThreshold = 1024 * 1024,
    maxFileSize = 1024 * 1024 * 5,
    maxRequestSize = 1024 * 1024 * 10
)
public class GameServlet extends HttpServlet {

    private int[][] carte;
    private int[] monsieurX;
    private final Map<String, int[]> joueurs = new HashMap<>();
    private int tourActuel = 1;
    private final int TOURS_MAX = 20;
    private boolean partieTerminee = false;
    private final Random rand = new Random();

    @Override
    public void init() {
        initialiserJeu();
    }

    private void initialiserJeu() {
        carte = new int[10][10]; // Par défaut
        placerMonsieurX(carte.length, carte[0].length);
        joueurs.clear();

        List<String> nomsJoueurs = Arrays.asList("A", "B", "C", "D");

        int rows = carte.length;
        int cols = carte[0].length;

        for (String nom : nomsJoueurs) {
            int x, y;
            do {
                x = rand.nextInt(cols);
                y = rand.nextInt(rows);
            } while (carte[y][x] == 1 || positionOccupeeParJoueur(x, y) || (monsieurX[0] == x && monsieurX[1] == y));
            joueurs.put(nom, new int[]{x, y});
        }

        tourActuel = 1;
        partieTerminee = false;

        getServletContext().setAttribute("carte", carte);
        getServletContext().setAttribute("monsieurX", monsieurX);
        getServletContext().setAttribute("joueurs", joueurs);
        getServletContext().setAttribute("tourActuel", tourActuel);
        getServletContext().setAttribute("partieTerminee", partieTerminee);
    }

    private void placerMonsieurX(int rows, int cols) {
        Random rand = new Random();
        int x, y;
        do {
            x = rand.nextInt(cols);
            y = rand.nextInt(rows);
        } while (carte[y][x] != 0); // éviter les murs
        monsieurX = new int[]{x, y}; // x=colonne, y=ligne
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession();

        partieTerminee = (boolean) getServletContext().getAttribute("partieTerminee");
        tourActuel = (int) getServletContext().getAttribute("tourActuel");

        String action = request.getParameter("action");
        if ("randomize".equals(action)) {
            if (!partieTerminee) {
                session.setAttribute("messageUpload", "L'action randomize est désactivée dans cette version.");
            }
        } else if (request.getParameter("recommencer") != null) {
            initialiserJeu();
            session.setAttribute("messageUpload", "Nouvelle partie commencée !");
        } else {
            String contentType = request.getContentType();
            if (contentType != null && contentType.toLowerCase().startsWith("multipart/form-data")) {
                try {
                    Part filePart = request.getPart("fichierCarte");
                    if (filePart != null && filePart.getSize() > 0) {
                        traiterFichierCSV(filePart);
                        session.setAttribute("messageUpload", "Carte chargée avec succès !");
                    }
                } catch (Exception e) {
                    session.setAttribute("erreurUpload", "Erreur: " + e.getMessage());
                }
            }

            String joueur = request.getParameter("joueur");
            String direction = request.getParameter("direction");
            if (joueur != null && direction != null && !partieTerminee) {
                if (tourActuel <= TOURS_MAX) {
                    deplacerJoueur(joueur, direction);

                    if (monsieurXAttrape()) {
                        partieTerminee = true;
                        session.setAttribute("messageUpload", "Félicitations ! Monsieur X a été attrapé au tour " + tourActuel + " !");
                        getServletContext().setAttribute("partieTerminee", partieTerminee);
                        request.setAttribute("partieTerminee", partieTerminee);
                    } else {
                        deplacerMonsieurX();
                    }

                    tourActuel++;

                    if (partieTerminee) {
                        session.setAttribute("messageUpload", "Félicitations ! Monsieur X a été attrapé.");
                    } else if (tourActuel > TOURS_MAX) {
                        partieTerminee = true;
                        session.setAttribute("messageUpload", "Partie terminée ! Les joueurs n'ont pas attrapé Monsieur X en " + TOURS_MAX + " tours.");
                    } else {
                        session.setAttribute("messageUpload", "Tour " + tourActuel + "/" + TOURS_MAX + " - Joueur déplacé et Monsieur X a bougé !");
                    }
                }
            }
        }

        getServletContext().setAttribute("carte", carte);
        getServletContext().setAttribute("monsieurX", monsieurX);
        getServletContext().setAttribute("joueurs", joueurs);
        getServletContext().setAttribute("tourActuel", tourActuel);
        getServletContext().setAttribute("partieTerminee", partieTerminee);

        request.setAttribute("carte", carte);
        request.setAttribute("monsieurX", monsieurX);
        request.setAttribute("joueurs", joueurs);
        request.setAttribute("tourActuel", tourActuel);
        request.setAttribute("partieTerminee", partieTerminee);
        request.setAttribute("messageUpload", session.getAttribute("messageUpload"));
        request.setAttribute("erreurUpload", session.getAttribute("erreurUpload"));

        request.getRequestDispatcher("game.jsp").forward(request, response);
    }

    private boolean monsieurXAttrape() {
        for (int[] pos : joueurs.values()) {
            if (pos[0] == monsieurX[0] && pos[1] == monsieurX[1]) {
                return true;
            }
        }
        return false;
    }

    private void traiterFichierCSV(Part filePart) throws IOException {
        int[][] nouvelleCarte = null;
        int rows = 0, cols = 0;

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(filePart.getInputStream(), StandardCharsets.UTF_8))) {

            String line;
            int rowIndex = 0;

            while ((line = reader.readLine()) != null) {
                line = line.trim().toUpperCase();

                if (line.startsWith("TAILLE:")) {
                    String[] tailleParts = line.split(":");
                    if (tailleParts.length == 3) {
                        cols = Integer.parseInt(tailleParts[1].trim());
                        rows = Integer.parseInt(tailleParts[2].trim());
                        nouvelleCarte = new int[rows][cols];
                    }
                }

                if (line.startsWith("LIGNE:") && nouvelleCarte != null && rowIndex < rows) {
                    String[] parts = line.substring(6).split("[:,]");
                    if (parts.length >= cols) {
                        for (int x = 0; x < cols; x++) {
                            nouvelleCarte[rowIndex][x] = Integer.parseInt(parts[x].trim());
                        }
                        rowIndex++;
                    }
                }
            }
        }

        if (nouvelleCarte == null) {
            throw new IOException("Fichier invalide : section TAILLE absente ou mal formée.");
        }

        this.carte = nouvelleCarte;
        placerMonsieurX(nouvelleCarte.length, nouvelleCarte[0].length);
        joueurs.clear();
        List<String> noms = Arrays.asList("A", "B", "C", "D");
        Set<String> positionsOccupées = new HashSet<>();

        positionsOccupées.add(monsieurX[0] + "-" + monsieurX[1]);

        rows = carte.length;
        cols = carte[0].length;

        for (String nom : noms) {
            int x, y;
            do {
                x = rand.nextInt(cols);
                y = rand.nextInt(rows);
            } while (
                carte[y][x] != 0 ||
                positionsOccupées.contains(x + "-" + y)
            );

            joueurs.put(nom, new int[]{x, y});
            positionsOccupées.add(x + "-" + y);
        }
    }

    private void deplacerJoueur(String joueur, String direction) {
        int[] position = joueurs.get(joueur);
        if (position != null) {
            int x = position[0];
            int y = position[1];
            int rows = carte.length;
            int cols = carte[0].length;

            switch (direction) {
                case "haut":
                    if (y > 0 && carte[y - 1][x] != 1) position[1]--;
                    break;
                case "bas":
                    if (y < rows - 1 && carte[y + 1][x] != 1) position[1]++;
                    break;
                case "gauche":
                    if (x > 0 && carte[y][x - 1] != 1) position[0]--;
                    break;
                case "droite":
                    if (x < cols - 1 && carte[y][x + 1] != 1) position[0]++;
                    break;
            }
            joueurs.put(joueur, position);
        }
    }

    private void deplacerMonsieurX() {
        int[] nouvellesPos = new int[2];
        boolean deplacementValide = false;
        int tentative = 0;

        int rows = carte.length;
        int cols = carte[0].length;

        while (!deplacementValide && tentative < 20) {
            int direction = rand.nextInt(4);
            nouvellesPos[0] = monsieurX[0];
            nouvellesPos[1] = monsieurX[1];

            switch (direction) {
                case 0: if (nouvellesPos[1] > 0) nouvellesPos[1]--; break;
                case 1: if (nouvellesPos[1] < rows - 1) nouvellesPos[1]++; break;
                case 2: if (nouvellesPos[0] > 0) nouvellesPos[0]--; break;
                case 3: if (nouvellesPos[0] < cols - 1) nouvellesPos[0]++; break;
            }

            if ((nouvellesPos[0] != monsieurX[0] || nouvellesPos[1] != monsieurX[1])
                && carte[nouvellesPos[1]][nouvellesPos[0]] != 1
                && !positionOccupeeParJoueur(nouvellesPos[0], nouvellesPos[1])) {
                deplacementValide = true;
            }
            tentative++;
        }

        if (deplacementValide) {
            monsieurX = nouvellesPos;
        }
    }

    private boolean positionOccupeeParJoueur(int x, int y) {
        for (int[] pos : joueurs.values()) {
            if (pos[0] == x && pos[1] == y) return true;
        }
        return false;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if (request.getAttribute("carte") == null) {
            request.setAttribute("carte", getServletContext().getAttribute("carte"));
            request.setAttribute("monsieurX", getServletContext().getAttribute("monsieurX"));
            request.setAttribute("joueurs", getServletContext().getAttribute("joueurs"));
            request.setAttribute("tourActuel", getServletContext().getAttribute("tourActuel"));
            request.setAttribute("partieTerminee", getServletContext().getAttribute("partieTerminee"));

            HttpSession session = request.getSession();
            request.setAttribute("messageUpload", session.getAttribute("messageUpload"));
            request.setAttribute("erreurUpload", session.getAttribute("erreurUpload"));
            session.removeAttribute("messageUpload");
            session.removeAttribute("erreurUpload");
        }

        request.getRequestDispatcher("game.jsp").forward(request, response);
    }
}
