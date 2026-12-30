package main.controller;

import main.Configuration;

import java.util.List;
import java.util.Optional;

import main.model.BilanNiveau;
import main.model.EtatSession;
import main.model.Niveau;
import main.model.Parcours;
import main.model.ResultatReponse;
import main.model.SessionNiveau;
import main.model.Utilisateur;
import main.service.CompteException;
import main.service.ServiceClassement;
import main.service.ServiceCompte;
import main.view.Theme;

/**
 * Le "C" de MVC : reçoit les actions de l'utilisateur (clics), met à jour le modèle, puis
 * dit à la vue quoi afficher.
 *   Vue --(appelle)--> Contrôleur --(modifie)--> Modèle
 *   Contrôleur --(via l'interface VueApplication)--> Vue
 * La vue ne modifie jamais le modèle directement.
 */
public class ControleurApplication {

    private final ServiceCompte serviceCompte;
    private final ServiceClassement serviceClassement;
    private final Parcours parcours;

    private VueApplication vue;
    private Utilisateur utilisateur;
    private SessionNiveau session;
    private int pointsGagnes;

    public ControleurApplication(ServiceCompte serviceCompte, ServiceClassement serviceClassement, Parcours parcours) {
        this.serviceCompte = serviceCompte;
        this.serviceClassement = serviceClassement;
        this.parcours = parcours;
    }

    /** La vue et le contrôleur se connaissent : on relie la vue après la construction */
    public void setVue(VueApplication vue) {
        this.vue = vue;
    }

    public void demarrer() {
        vue.afficherConnexion(null);
    }

    // Comptes

    public void connecter(String pseudo, String motDePasse) {
        try {
            utilisateur = serviceCompte.connecter(pseudo, motDePasse);
            appliquerApparenceUtilisateur();
            afficherMenu();
        } catch (CompteException e) {
            vue.afficherConnexion(e.getMessage());
        }
    }

    public void creerCompte(String pseudo, String motDePasse) {
        try {
            utilisateur = serviceCompte.creerCompte(pseudo, motDePasse);
            appliquerApparenceUtilisateur();
            afficherMenu();
        } catch (CompteException e) {
            vue.afficherConnexion(e.getMessage());
        }
    }

    public void deconnecter() {
        utilisateur = null;
        session = null;
        vue.afficherConnexion(null);
    }
private void appliquerApparenceUtilisateur() {
        Theme.appliquerTheme(utilisateur.isThemeClair());
        Theme.appliquerAccentParNom(utilisateur.getAccent());
        Theme.changerTailleTexte(utilisateur.getEchelleTexte());
    }

    public void sauvegarderApparence() {
        if (utilisateur == null) {
            return;
        }
        utilisateur.setThemeClair(Theme.themeClair);
        utilisateur.setAccent(Theme.nomAccent);
        utilisateur.setEchelleTexte(Theme.echelleTexte);
        serviceCompte.sauvegarder(utilisateur);
    }
    //Menu

    public void afficherMenu() {
        session = null;
        vue.afficherMenu(utilisateur, parcours);
    }

    /** Reprendre = lance le premier niveau non terminé. */
    public void reprendre() {
        Optional<Niveau> aReprendre = parcours.niveauAReprendre(utilisateur);
        if (aReprendre.isPresent()) {
            lancerNiveau(aReprendre.get());
        } else {
            vue.afficherMessage("Tu as terminé tous les niveaux disponibles. Bravo !");
        }
    }

    /** Revenir au début = lance le niveau 1. La progression déjà acquise n'est pas effacée (on espère que ça fonctionne vraiment). */
    public void recommencerAuDebut() {
        Optional<Niveau> premier = parcours.premier();
        if (premier.isPresent()) {
            lancerNiveau(premier.get());
        } else {
            vue.afficherMessage("Aucun niveau n'est disponible.");
        }
    }

    public void afficherClassement() {
        vue.afficherClassement(serviceClassement.meilleurs(Configuration.TAILLE_CLASSEMENT), utilisateur);
    }
    public void afficherApparence() {
        vue.afficherApparence(utilisateur);
    }
    /** Change l'avatar pour le suivant dans la liste, puis sauvegarde. */
    public void changerAvatar() {
        String[] avatars = {"🦊", "🐼", "🦉", "🐸", "🦁", "🐙", "🤖", "👾"};
        int index = 0;
        for (int i = 0; i < avatars.length; i++) {
            if (avatars[i].equals(utilisateur.getAvatar())) {
                index = i;
                break;
            }
        }
        utilisateur.setAvatar(avatars[(index + 1) % avatars.length]);
        serviceCompte.sauvegarder(utilisateur);
        afficherApparence();
    }
    public void changerCouleur() {
        String[] couleurs = {"bleu", "rouge", "vert", "violet", "orange", "jaune"};
        int index = 0;
        for (int i = 0; i < couleurs.length; i++) {
            if (couleurs[i].equals(utilisateur.getCouleur())) {
                index = i;
                break;
            }
        }
        utilisateur.setCouleur(couleurs[(index + 1) % couleurs.length]);
        serviceCompte.sauvegarder(utilisateur);
        afficherApparence();
    }

    // Jeu

    /** Point d'entrée pour démarrer un niveau */
    public void lancerNiveau(Niveau niveau) {
        if (!parcours.estDebloque(utilisateur, niveau)) {
            vue.afficherMessage("Ce niveau n'est pas encore débloqué.");
            return;
        }
        session = new SessionNiveau(niveau, Configuration.ESSAIS_PAR_NIVEAU);
        pointsGagnes = 0;
        vue.afficherQuestion(session);
    }

    public void validerReponse(List<String> reponses) {
        if (session == null || session.estTerminee()) {
            return;
        }
        int indexQuestion = session.getQuestionCourante();
        ResultatReponse resultat = session.soumettre(reponses);

        String explication = "";
        if (resultat == ResultatReponse.BONNE_REPONSE || resultat == ResultatReponse.NIVEAU_REUSSI) {
            explication = session.getNiveau().getExplication(indexQuestion);
        }
        if (resultat == ResultatReponse.NIVEAU_REUSSI) {
            enregistrerReussite();
        }
        vue.afficherRetour(resultat, session, explication);
    }

    /** Continuer = question suivante, ou bilan si le niveau est fini. */
    public void continuer() {
        if (session == null) {
            return;
        }
        if (session.getEtat() == EtatSession.EN_COURS) {
            vue.afficherQuestion(session);
            return;
        }
        boolean reussi = session.getEtat() == EtatSession.REUSSI;
        boolean suivant = parcours.suivantApres(session.getNiveau().getNumero()).isPresent();
        vue.afficherBilan(new BilanNiveau(session.getNiveau(), reussi, pointsGagnes, suivant, utilisateur.getScore()));
    }

    public void rejouerNiveau() {
        if (session != null) {
            lancerNiveau(session.getNiveau());
        }
    }

    public void niveauSuivant() {
        if (session == null) {
            return;
        }
        parcours.suivantApres(session.getNiveau().getNumero()).ifPresent(this::lancerNiveau);
    }

    private void enregistrerReussite() {
        boolean premiereFois = utilisateur.enregistrerReussite(
                session.getNiveau().getNumero(), Configuration.POINTS_PAR_NIVEAU);
        pointsGagnes = premiereFois ? Configuration.POINTS_PAR_NIVEAU : 0;
        if (premiereFois) {
            serviceCompte.sauvegarder(utilisateur);
        }
    }
}
