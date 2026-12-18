package model;

import main.model.NiveauQCM;

import java.util.ArrayList;
import java.util.List;

/* Fabrique de niveaux factices pour les tests.
 * Dans chaque question la bonne réponse est "bonne" et la mauvaise est "mauvaise".
 */
public final class NiveauxDeTest {

    public static final List<String> BONNE = List.of("bonne");
    public static final List<String> MAUVAISE = List.of("mauvaise");

    private NiveauxDeTest() { }

    public static NiveauQCM qcm(int numero, int nombreQuestions) {
        List<NiveauQCM.Question> questions = new ArrayList<>();
        for (int i = 1; i <= nombreQuestions; i++) {
            questions.add(new NiveauQCM.Question("Question " + i, List.of("bonne", "mauvaise"), 0, "Explication " + i));
        }
        return new NiveauQCM(numero, "Niveau " + numero, "Leçon " + numero, questions);
    }
}