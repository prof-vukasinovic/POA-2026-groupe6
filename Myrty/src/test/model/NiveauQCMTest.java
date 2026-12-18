package model;

import main.model.*;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NiveauQCMTest {

    private NiveauQCM niveau() {
        return new NiveauQCM(1, "Test", "", List.of(
                new NiveauQCM.Question("Q1", List.of("a", "b", "c"), 1, "parce que")));
    }

    @Test
    void laBonneOptionEstAcceptee() {
        assertTrue(niveau().verifier(0, List.of("b")));
    }

    @Test
    void uneMauvaiseOptionOuUneReponseVideEstRefusee() {
        assertFalse(niveau().verifier(0, List.of("a")));
        assertFalse(niveau().verifier(0, List.of()));
        assertFalse(niveau().verifier(0, null));
    }

    @Test
    void lesInformationsDuNiveauSontAccessibles() {
        NiveauQCM niveau = niveau();
        assertEquals(TypeNiveau.QCM, niveau.getType());
        assertEquals(1, niveau.getNombreQuestions());
        assertEquals("parce que", niveau.getExplication(0));
    }

    @Test
    void uneQuestionIncoherenteEstRefusee() {
        assertThrows(IllegalArgumentException.class,
                () -> new NiveauQCM.Question("Q", List.of("seule option"), 0, ""));
        assertThrows(IllegalArgumentException.class,
                () -> new NiveauQCM.Question("Q", List.of("a", "b"), 2, ""));
    }

    @Test
    void unNiveauSansQuestionEstRefuse() {
        assertThrows(IllegalArgumentException.class, () -> new NiveauQCM(1, "Vide", "", List.of()));
    }

    @Test
    void unIndexDeQuestionInexistantEstRefuse() {
        assertThrows(IndexOutOfBoundsException.class, () -> niveau().verifier(5, List.of("a")));
    }
}