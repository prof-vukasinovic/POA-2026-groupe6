package main.model;

/**
 * Ce qui s'est passé quand on a compilé puis lancé le code de l'élève.
 * sortie = ce que l'écran doit afficher (texte du programme, ou messages d'erreur).
 */
public record ResultatExecution(Etat etat, String sortie) {

    public enum Etat {
        REUSSI,
        ERREUR_COMPILATION,
        ERREUR_EXECUTION,
        TEMPS_DEPASSE
    }

    public boolean estReussi() {
        return etat == Etat.REUSSI;
    }
}
