package main.model;

import java.util.List;
import java.util.Objects;

/**
 * Niveau de type "code" : l'élève écrit un vrai programme, puis l'exécute.
 *
 * La réponse est une liste d'un seul élément : ce que son programme a affiché.
 * On compare le résultat et pas le code, car il y a plusieurs façons d'écrire un programme juste.
 */
public class NiveauCode extends Niveau {

    /* Même principe que QCM. */
    public record Question(String consigne, String codeDeDepart, String sortieAttendue, String explication) {
        public Question {
            Objects.requireNonNull(consigne, "La consigne est obligatoire.");
            Objects.requireNonNull(codeDeDepart, "Le code de départ est obligatoire.");
            Objects.requireNonNull(sortieAttendue, "La sortie attendue est obligatoire.");
            explication = explication == null ? "" : explication;
        }
    }

    private final List<Question> questions;

    public NiveauCode(int numero, String titre, String lecon, List<Question> questions) {
        super(numero, titre, lecon);
        exigerQuestions(questions);
        this.questions = List.copyOf(questions);
    }

    public Question getQuestion(int index) {
        verifierIndex(index);
        return questions.get(index);
    }

    @Override
    public TypeNiveau getType() {
        return TypeNiveau.CODE;
    }

    @Override
    public int getNombreQuestions() {
        return questions.size();
    }

    @Override
    public boolean verifier(int indexQuestion, List<String> reponses) {
        Question question = getQuestion(indexQuestion);
        if (reponses == null || reponses.size() != 1) {
            return false;
        }
        return nettoyer(reponses.get(0)).equals(nettoyer(question.sortieAttendue()));
    }

    @Override
    public String getExplication(int indexQuestion) {
        return getQuestion(indexQuestion).explication();
    }

    /** Ignore les espaces en fin de ligne et les lignes vides au début et à la fin. */
    private static String nettoyer(String sortie) {
        return sortie.replaceAll("[ \\t\\r]+\\n", "\n").strip();
    }
}
