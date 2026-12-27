package controller;

import main.Configuration;
import model.NiveauxDeTest;
import main.controller.ControleurApplication;
import main.controller.VueApplication;
import main.model.BilanNiveau;
import main.model.Parcours;
import main.model.ResultatReponse;
import main.model.SessionNiveau;
import main.model.Utilisateur;
import persistence.DepotUtilisateursMemoire;
import main.service.EncodeurEnClair;
import main.service.ServiceClassement;
import main.service.ServiceCompilateur;
import main.service.ServiceCompte;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

/* Teste le contrôleur SANS Swing, grâce à une fausse vue qui note ce qu'on lui demande d'afficher. */
class ControleurApplicationTest {

    /* Fausse vue : mémorise le dernier appel de chaque méthode. */
    private static class FausseVue implements VueApplication {
        String messageConnexion;
        boolean connexionAffichee;
        Utilisateur utilisateurDuMenu;
        SessionNiveau session;
        ResultatReponse dernierResultat;
        String derniereExplication;
        BilanNiveau bilan;
        String message;
        List<Utilisateur> classement;
        boolean compilateurAffiche;
        boolean choixNiveauAffiche;

        @Override
        public void afficherConnexion(String message) {
            connexionAffichee = true;
            messageConnexion = message;
        }

        @Override
        public void afficherMenu(Utilisateur utilisateur, Parcours parcours) {
            utilisateurDuMenu = utilisateur;
        }

        @Override
        public void afficherQuestion(SessionNiveau session) {
            this.session = session;
        }

        @Override
        public void afficherRetour(ResultatReponse resultat, SessionNiveau session, String explication) {
            dernierResultat = resultat;
            derniereExplication = explication;
        }

        @Override
        public void afficherBilan(BilanNiveau bilan) {
            this.bilan = bilan;
        }

        @Override
        public void afficherClassement(List<Utilisateur> classement, Utilisateur utilisateurCourant) {
            this.classement = classement;
        }

        @Override
        public void afficherChoixNiveau(Utilisateur utilisateur, Parcours parcours) {
            choixNiveauAffiche = true;
        }

        @Override
        public void afficherCompilateur() {
            compilateurAffiche = true;
        }

        @Override
        public void afficherMessage(String message) {
            this.message = message;
        }
    }

    private FausseVue vue;
    private DepotUtilisateursMemoire depot;
    private ControleurApplication controleur;

    @BeforeEach
    void preparer() {
        vue = new FausseVue();
        depot = new DepotUtilisateursMemoire();
        // Trois niveaux : 1 (2 questions), 2 (1 question), 3 (1 question)
        Parcours parcours = new Parcours(List.of(
                NiveauxDeTest.qcm(1, 2), NiveauxDeTest.qcm(2, 1), NiveauxDeTest.qcm(3, 1)));
        controleur = new ControleurApplication(new ServiceCompte(depot, new EncodeurEnClair()),
                new ServiceClassement(depot), new ServiceCompilateur(5), parcours);
        controleur.setVue(vue);
        controleur.creerCompte("alice", "secret");
    }

    private void reussirLeNiveauEnCours() {
        int questions = vue.session.getNiveau().getNombreQuestions();
        for (int i = 0; i < questions; i++) {
            controleur.validerReponse(NiveauxDeTest.BONNE);
            if (i < questions - 1) {
                controleur.continuer();
            }
        }
        controleur.continuer();
    }

    private void echouerLeNiveauEnCours() {
        for (int i = 0; i < Configuration.ESSAIS_PAR_NIVEAU; i++) {
            controleur.validerReponse(NiveauxDeTest.MAUVAISE);
        }
        controleur.continuer();
    }

    @Test
    void demarrerAfficheLEcranDeConnexion() {
        controleur.demarrer();
        assertTrue(vue.connexionAffichee);
        assertNull(vue.messageConnexion);
    }

    @Test
    void leJoueurPeutOuvrirLaListeDesNiveaux() {
        controleur.afficherChoixNiveau();
        assertTrue(vue.choixNiveauAffiche);
    }

    @Test
    void leBoutonCompilateurOuvreLeCompilateur() {
        controleur.afficherCompilateur();
        assertTrue(vue.compilateurAffiche);
    }

    @Test
    void leCodeDeLEleveEstExecute() throws Exception {
        String code = "public class Main { public static void main(String[] a) { System.out.print(1 + 2); } }";
        assertEquals("3", controleur.executerCode(code).sortie());
    }

    @Test
    void creerUnCompteAmeneAuMenu() {
        assertEquals("alice", vue.utilisateurDuMenu.getPseudo());
    }

    @Test
    void uneErreurDeCompteRevientAuxEcranDeConnexionAvecUnMessage() {
        controleur.connecter("alice", "faux");
        assertNotNull(vue.messageConnexion);
        controleur.creerCompte("alice", "autre1");
        assertTrue(vue.messageConnexion.contains("déjà"));
    }

    @Test
    void reprendreLanceLePremierNiveauPourUnNouveauJoueur() {
        controleur.reprendre();
        assertEquals(1, vue.session.getNiveau().getNumero());
        assertEquals(Configuration.ESSAIS_PAR_NIVEAU, vue.session.getEssaisRestants());
    }

    @Test
    void reussirUnNiveauDonneDesPointsEnregistreLaProgressionEtProposeLeSuivant() {
        controleur.reprendre();
        controleur.validerReponse(NiveauxDeTest.BONNE);
        assertEquals(ResultatReponse.BONNE_REPONSE, vue.dernierResultat);
        assertEquals("Explication 1", vue.derniereExplication);
        controleur.continuer();
        assertEquals(1, vue.session.getQuestionCourante());

        controleur.validerReponse(NiveauxDeTest.BONNE);
        assertEquals(ResultatReponse.NIVEAU_REUSSI, vue.dernierResultat);
        controleur.continuer();

        assertTrue(vue.bilan.reussi());
        assertEquals(Configuration.POINTS_PAR_NIVEAU, vue.bilan.pointsGagnes());
        assertTrue(vue.bilan.suivantDisponible());
        Utilisateur alice = depot.trouver("alice").orElseThrow();
        assertEquals(1, alice.getDernierNiveauTermine());
        assertEquals(Configuration.POINTS_PAR_NIVEAU, alice.getScore());
    }

    @Test
    void niveauSuivantLanceLeNiveauDebloque() {
        controleur.reprendre();
        reussirLeNiveauEnCours();
        controleur.niveauSuivant();
        assertEquals(2, vue.session.getNiveau().getNumero());
    }

    @Test
    void echouerUnNiveauNeDonneNiPointNiProgression() {
        controleur.reprendre();
        echouerLeNiveauEnCours();
        assertFalse(vue.bilan.reussi());
        assertEquals(0, vue.bilan.pointsGagnes());
        Utilisateur alice = depot.trouver("alice").orElseThrow();
        assertEquals(0, alice.getDernierNiveauTermine());
        assertEquals(0, alice.getScore());
    }

    @Test
    void rejouerUnNiveauEchoueRelanceUneNouvelleSession() {
        controleur.reprendre();
        SessionNiveau premiere = vue.session;
        echouerLeNiveauEnCours();
        controleur.rejouerNiveau();
        assertFalse(premiere == vue.session);
        assertEquals(Configuration.ESSAIS_PAR_NIVEAU, vue.session.getEssaisRestants());
    }

    @Test
    void rejouerUnNiveauDejaReussiNeDonnePasDeNouveauxPoints() {
        controleur.reprendre();
        reussirLeNiveauEnCours();
        controleur.rejouerNiveau();
        reussirLeNiveauEnCours();
        assertEquals(0, vue.bilan.pointsGagnes());
        assertEquals(Configuration.POINTS_PAR_NIVEAU, depot.trouver("alice").orElseThrow().getScore());
    }

    @Test
    void reprendreContinueApresLeDernierNiveauTermine() {
        controleur.reprendre();
        reussirLeNiveauEnCours();
        controleur.afficherMenu();
        controleur.reprendre();
        assertEquals(2, vue.session.getNiveau().getNumero());
    }

    @Test
    void rejouerLeNiveauUnNEffacePasLaProgression() {
        controleur.reprendre();
        reussirLeNiveauEnCours();
        controleur.lancerNiveau(NiveauxDeTest.qcm(1, 2));
        assertEquals(1, vue.session.getNiveau().getNumero());
        assertEquals(1, depot.trouver("alice").orElseThrow().getDernierNiveauTermine());
    }

    @Test
    void unNiveauNonDebloqueNePeutPasEtreLance() {
        controleur.reprendre();
        controleur.lancerNiveau(NiveauxDeTest.qcm(3, 1));
        assertTrue(vue.message.contains("débloqué"));
        assertEquals(1, vue.session.getNiveau().getNumero());
    }

    @Test
    void quandToutEstTermineReprendreAfficheUnMessage() {
        controleur.reprendre();
        reussirLeNiveauEnCours();
        controleur.niveauSuivant();
        reussirLeNiveauEnCours();
        controleur.niveauSuivant();
        reussirLeNiveauEnCours();
        assertFalse(vue.bilan.suivantDisponible());
        controleur.afficherMenu();
        controleur.reprendre();
        assertTrue(vue.message.contains("terminé"));
    }

    @Test
    void validerSansSessionNeFaitRien() {
        controleur.validerReponse(NiveauxDeTest.BONNE);
        assertNull(vue.dernierResultat);
    }

    @Test
    void leClassementEstTransmisALaVue() {
        controleur.afficherClassement();
        assertEquals(1, vue.classement.size());
    }

    @Test
    void sedeconnecterRamenebALEcranDeConnexion() {
        controleur.reprendre();
        controleur.deconnecter();
        assertTrue(vue.connexionAffichee);
        controleur.validerReponse(NiveauxDeTest.BONNE); // plus de session : sans effet
        assertNull(vue.dernierResultat);
    }
}