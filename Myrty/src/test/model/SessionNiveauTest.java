package model;

import main.model.*;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SessionNiveauTest {

    @Test
    void uneSessionCommenceAvecTousSesEssais() {
        SessionNiveau session = new SessionNiveau(NiveauxDeTest.qcm(1, 2), 3);
        assertEquals(3, session.getEssaisRestants());
        assertEquals(0, session.getQuestionCourante());
        assertEquals(EtatSession.EN_COURS, session.getEtat());
    }

    @Test
    void uneBonneReponseFaitAvancerSansCouterDEssai() {
        SessionNiveau session = new SessionNiveau(NiveauxDeTest.qcm(1, 2), 3);
        assertEquals(ResultatReponse.BONNE_REPONSE, session.soumettre(NiveauxDeTest.BONNE));
        assertEquals(1, session.getQuestionCourante());
        assertEquals(3, session.getEssaisRestants());
    }

    @Test
    void uneMauvaiseReponseCouteUnEssaiEtNeFaitPasAvancer() {
        SessionNiveau session = new SessionNiveau(NiveauxDeTest.qcm(1, 2), 3);
        assertEquals(ResultatReponse.MAUVAISE_REPONSE, session.soumettre(NiveauxDeTest.MAUVAISE));
        assertEquals(0, session.getQuestionCourante());
        assertEquals(2, session.getEssaisRestants());
    }

    @Test
    void repondreBienATouteLesQuestionsReussitLeNiveau() {
        SessionNiveau session = new SessionNiveau(NiveauxDeTest.qcm(1, 2), 3);
        session.soumettre(NiveauxDeTest.BONNE);
        assertEquals(ResultatReponse.NIVEAU_REUSSI, session.soumettre(NiveauxDeTest.BONNE));
        assertEquals(EtatSession.REUSSI, session.getEtat());
        assertTrue(session.estTerminee());
    }

    @Test
    void troisErreursFontEchouerLeNiveau() {
        SessionNiveau session = new SessionNiveau(NiveauxDeTest.qcm(1, 2), 3);
        session.soumettre(NiveauxDeTest.MAUVAISE);
        session.soumettre(NiveauxDeTest.MAUVAISE);
        assertEquals(ResultatReponse.NIVEAU_ECHOUE, session.soumettre(NiveauxDeTest.MAUVAISE));
        assertEquals(EtatSession.ECHOUE, session.getEtat());
    }

    @Test
    void lesEssaisSontPartagesEntreToutesLesQuestions() {
        SessionNiveau session = new SessionNiveau(NiveauxDeTest.qcm(1, 3), 3);
        session.soumettre(NiveauxDeTest.MAUVAISE); // question 1 : 1 erreur
        session.soumettre(NiveauxDeTest.BONNE);
        session.soumettre(NiveauxDeTest.MAUVAISE); // question 2 : 2e erreur
        session.soumettre(NiveauxDeTest.BONNE);
        assertEquals(1, session.getEssaisRestants());
        assertFalse(session.estTerminee());
        assertEquals(ResultatReponse.NIVEAU_ECHOUE, session.soumettre(NiveauxDeTest.MAUVAISE));
    }

    @Test
    void onNePeutPlusRepondreQuandLeNiveauEstTermine() {
        SessionNiveau session = new SessionNiveau(NiveauxDeTest.qcm(1, 1), 3);
        session.soumettre(NiveauxDeTest.BONNE);
        assertThrows(IllegalStateException.class, () -> session.soumettre(NiveauxDeTest.BONNE));
    }

    @Test
    void ilFautAuMoinsUnEssai() {
        assertThrows(IllegalArgumentException.class, () -> new SessionNiveau(NiveauxDeTest.qcm(1, 1), 0));
    }
}