package com.monjeu;

public class Joueur {
    private String nom;
    private String prenom;
    private int age;
    private String login;
    private String motDePasse;

    // Constructeur
    public Joueur(String nom, String prenom, int age, String login, String motDePasse) {
        this.nom = nom;
        this.prenom = prenom;
        this.age = age;
        this.login = login;
        this.motDePasse = motDePasse;
    }

    // Getters
    public String getNom() { return nom; }
    public String getPrenom() { return prenom; }
    public int getAge() { return age; }
    public String getLogin() { return login; }
    public String getMotDePasse() { return motDePasse; }

    // Méthode pour vérifier si le joueur est majeur
    public boolean estMajeur() {
        return age >= 18;
    }

    @Override
    public String toString() {
        return "Joueur{" +
                "nom='" + nom + '\'' +
                ", prenom='" + prenom + '\'' +
                ", age=" + age +
                ", login='" + login + '\'' +
                ", motDePasse='" + motDePasse + '\'' +
                '}';
    }
}
