package main.model;

import java.util.Objects;

/**
 * Un compte : pseudo, mot de passe, progression et score.
 *
 * La progression est représentée par le numéro du dernier niveau terminé (0 = aucun).
 * Elle ne peut qu'augmenter : rejouer un ancien niveau ne fait jamais reculer le joueur
 * (c'est ce qui permettra plus tard de "revenir à un niveau déjà terminé" sans rien perdre).
 *
 * Le champ motDePasse contient la valeur STOCKÉE : aujourd'hui le mot de passe en clair. 
 * (Pas de hachage je sais pas comment faire).
 */
public class Utilisateur {

    private final String pseudo;
    private final String motDePasse;
    private int dernierNiveauTermine;
    private int score;
    private String avatar;
    private String couleur;
    private boolean themeClair=false;
    private String accent ="Violet";
    private double echelleTexte=1.0;

    /** Nouveau compte : aucune progression, aucun point. */
    public Utilisateur(String pseudo, String motDePasse) {
        this(pseudo, motDePasse, 0, 0);
    }

    /** Compte existant (relu depuis le fichier). */
    public Utilisateur(String pseudo, String motDePasse, int dernierNiveauTermine, int score) {
        this(pseudo, motDePasse, dernierNiveauTermine, score, "🦊", "bleu");
    }

    /** Compte avec personnalisation. */
    public Utilisateur(String pseudo, String motDePasse, int dernierNiveauTermine, int score,
                       String avatar, String couleur) {
        this.pseudo = Objects.requireNonNull(pseudo);
        this.motDePasse = Objects.requireNonNull(motDePasse);
        this.dernierNiveauTermine = Math.max(0, dernierNiveauTermine);
        this.score = Math.max(0, score);
        this.avatar = (avatar == null || avatar.isBlank()) ? "🦊" : avatar;
        this.couleur = (couleur == null || couleur.isBlank()) ? "bleu" : couleur;
    }

    public boolean enregistrerReussite(int numeroNiveau, int points) {
        if (numeroNiveau <= dernierNiveauTermine) {
            return false;
        }
        dernierNiveauTermine = numeroNiveau;
        score += points;
        return true;
    }

    public String getPseudo() {
        return pseudo;
    }

    public String getMotDePasse() {
        return motDePasse;
    }

    public int getDernierNiveauTermine() {
        return dernierNiveauTermine;
    }

    public int getScore() {
        return score;
    }

    public String getAvatar() {
        return avatar;
    }

    public void setAvatar(String avatar) {
        if (avatar != null && !avatar.isBlank()) {
            this.avatar = avatar;
        }
    }

    public String getCouleur() {
        return couleur;
    }

    public void setCouleur(String couleur) {
        if (couleur != null && !couleur.isBlank()) {
            this.couleur = couleur;
        }
    }
    public boolean isThemeClair(){return themeClair;}
    public void setThemeClair(boolean themeClair){this.themeClair=themeClair;}
    public String getAccent(){return accent;}
    public void setAccent(String accent){this.accent=accent;}
    public double getEchelleTexte(){return echelleTexte;}
    public void setEchelleTexte(double echelleTexte){this.echelleTexte = echelleTexte;}
}

