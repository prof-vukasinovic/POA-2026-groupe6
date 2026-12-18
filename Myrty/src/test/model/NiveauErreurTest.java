package model;

import main.model.*;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NiveauErreurTest {

    private NiveauErreur niveau() {
        NiveauErreur.Question question = new NiveauErreur.Question("Corrige", "int x = 5",
                List.of("int x = 5;", "int x = 5; // ok"), "il manquait ;");
        return new NiveauErreur(3, "Erreurs", "", List.of(question));
    }

    @Test
    void laCorrectionExacteEstAcceptee() {
        assertTrue(niveau().verifier(0, List.of("int x = 5;")));
    }

    @Test
    void laMiseEnFormeNeChangePasLeResultat() {
        assertTrue(niveau().verifier(0, List.of("  int   x=5 ;  ")));
    }

    @Test
    void leCodeNonCorrigeEstRefuse() {
        assertFalse(niveau().verifier(0, List.of("int x = 5")));
    }

    @Test
    void uneCorrectionAlternativeEstAcceptee() {
        assertTrue(niveau().verifier(0, List.of("int x = 5; // ok")));
    }

    @Test
    void ilFautAuMoinsUneCorrection() {
        assertThrows(IllegalArgumentException.class, () -> new NiveauErreur.Question("", "code", List.of(), ""));
    }
}