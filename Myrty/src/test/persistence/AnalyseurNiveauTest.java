package persistence;

import main.model.*;
import main.persistence.*;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AnalyseurNiveauTest {

    private final AnalyseurNiveau analyseur = new AnalyseurNiveau();

    private Niveau analyser(String... lignes) throws FormatNiveauException {
        return analyseur.analyser(1, List.of(lignes));
    }

    private String messageErreur(String... lignes) {
        return assertThrows(FormatNiveauException.class, () -> analyser(lignes)).getMessage();
    }

    @Test
    void unQcmEstLuCorrectement() throws Exception {
        Niveau niveau = analyser(
                "# commentaire ignoré",
                "TYPE: QCM",
                "TITRE: Mon titre",
                "LECON: ligne 1",
                "ligne 2",
                "---",
                "QUESTION: Quelle option ?",
                "OPTION: a",
                "OPTION: b",
                "BONNE: 2",
                "EXPLICATION: parce que");
        assertEquals(TypeNiveau.QCM, niveau.getType());
        assertEquals("Mon titre", niveau.getTitre());
        assertEquals("ligne 1\nligne 2", niveau.getLecon());
        NiveauQCM qcm = (NiveauQCM) niveau;
        assertEquals(List.of("a", "b"), qcm.getQuestion(0).options());
        assertTrue(qcm.verifier(0, List.of("b")));
        assertEquals("parce que", qcm.getExplication(0));
    }

    @Test
    void unTexteATrousAvecCodeSurPlusieursLignesEtReponsesAlternatives() throws Exception {
        Niveau niveau = analyser(
                "TYPE: TROUS",
                "TITRE: Trous",
                "---",
                "ENONCE:",
                "int a = 1;",
                "___ b = ___;",
                "REPONSE: int",
                "REPONSE: a + 1 | 2");
        NiveauTXT txt = (NiveauTXT) niveau;
        assertEquals("int a = 1;\n___ b = ___;", txt.getQuestion(0).enonce());
        assertTrue(txt.verifier(0, List.of("int", "2")));
        assertTrue(txt.verifier(0, List.of("int", "a+1")));
    }

    @Test
    void uneCorrectionDErreursPeutContenirPlusieursLignes() throws Exception {
        Niveau niveau = analyser(
                "TYPE: ERREUR",
                "TITRE: Erreurs",
                "---",
                "ENONCE:",
                "int x = 5",
                "System.out.println(x);",
                "CORRECTION:",
                "int x = 5;",
                "System.out.println(x);");
        NiveauErreur erreur = (NiveauErreur) niveau;
        assertTrue(erreur.verifier(0, List.of("int x = 5;\nSystem.out.println(x);")));
        assertEquals("Ce code contient une erreur. Corrige-la.", erreur.getQuestion(0).consigne());
    }

    @Test
    void unNiveauCodeEstLuCorrectement() throws Exception {
        Niveau niveau = analyser(
                "TYPE: CODE",
                "TITRE: Code",
                "---",
                "CONSIGNE: Affiche 1 puis 2",
                "SORTIE:",
                "1",
                "2");
        assertEquals(TypeNiveau.CODE, niveau.getType());
        assertTrue(niveau.verifier(0, List.of("1\n2\n")));
        // Sans champ DEPART, l'élève reçoit un programme vide à compléter.
        assertTrue(((NiveauCode) niveau).getQuestion(0).codeDeDepart().contains("class Main"));
    }

    @Test
    void lesQuestionsSontDansLOrdreDuFichier() throws Exception {
        Niveau niveau = analyser("TYPE: QCM", "TITRE: t", "---",
                "QUESTION: Q1", "OPTION: a", "OPTION: b", "BONNE: 1", "---",
                "QUESTION: Q2", "OPTION: a", "OPTION: b", "BONNE: 2", "---");
        assertEquals(2, niveau.getNombreQuestions());
        assertEquals("Q2", ((NiveauQCM) niveau).getQuestion(1).enonce());
    }

    @Test
    void unTypeInconnuEstSignale() {
        assertTrue(messageErreur("TYPE: PUZZLE", "TITRE: t", "---", "QUESTION: q").contains("PUZZLE"));
    }

    @Test
    void unChampInconnuEstSignaleAvecLeNumeroDeLaQuestion() {
        String message = messageErreur("TYPE: QCM", "TITRE: t", "---",
                "QUESTION: Q1", "OPTIONS: a", "BONNE: 1");
        assertTrue(message.contains("question 1"));
        assertTrue(message.contains("OPTIONS"));
    }

    @Test
    void uneBonneReponseHorsLimitesEstSignalee() {
        String message = messageErreur("TYPE: QCM", "TITRE: t", "---",
                "QUESTION: Q1", "OPTION: a", "OPTION: b", "BONNE: 3");
        assertTrue(message.contains("question 1"));
    }

    @Test
    void uneBonneReponseNonNumeriqueEstSignalee() {
        assertTrue(messageErreur("TYPE: QCM", "TITRE: t", "---",
                "QUESTION: Q1", "OPTION: a", "OPTION: b", "BONNE: deux").contains("BONNE"));
    }

    @Test
    void unNombreDeTrousIncoherentEstSignale() {
        assertTrue(messageErreur("TYPE: TROUS", "TITRE: t", "---",
                "ENONCE: ___ x = ___;", "REPONSE: int").contains("trou"));
    }

    @Test
    void unChampObligatoireManquantEstSignale() {
        assertTrue(messageErreur("TYPE: QCM", "---", "QUESTION: q").contains("TITRE"));
    }

    @Test
    void ilFautAuMoinsUneQuestion() {
        assertTrue(messageErreur("TYPE: QCM", "TITRE: t").contains("question"));
    }

    @Test
    void duTexteEnDehorsDUnChampEstSignaleAvecSaLigne() {
        assertTrue(messageErreur("# commentaire", "du texte perdu", "TYPE: QCM").contains("ligne 2"));
    }
}