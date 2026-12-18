package model;

import main.model.*;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NiveauTXTTest {

    private NiveauTXT niveau() {
        NiveauTXT.Question question = new NiveauTXT.Question("Complète", "___ total = ___;",
                List.of(List.of("int"), List.of("a + b", "b + a")), "");
        return new NiveauTXT(2, "Trous", "", List.of(question));
    }

    @Test
    void lesTrousSontComptes() {
        assertEquals(2, NiveauTXT.compterTrous("___ x = ___;"));
        assertEquals(0, NiveauTXT.compterTrous("int x = 1;"));
    }

    @Test
    void toutesLesReponsesCorrectesSontAcceptees() {
        assertTrue(niveau().verifier(0, List.of("int", "a + b")));
    }

    @Test
    void uneAutreReponseAccepteeFonctionne() {
        assertTrue(niveau().verifier(0, List.of("int", "b+a")));
    }

    @Test
    void uneSeuleMauvaiseReponseSuffitAEchouer() {
        assertFalse(niveau().verifier(0, List.of("int", "a - b")));
        assertFalse(niveau().verifier(0, List.of("Int", "a + b")));
    }

    @Test
    void ilFautAutantDeReponsesQueDeTrous() {
        assertFalse(niveau().verifier(0, List.of("int")));
    }

    @Test
    void unTrouLaisseVideEstRefuse() {
        assertFalse(niveau().verifier(0, List.of("int", "  ")));
    }

    @Test
    void lenonceDoitContenirAutantDeTrousQueDeReponses() {
        assertThrows(IllegalArgumentException.class, () -> new NiveauTXT.Question("", "___ x;", List.of(), ""));
        assertThrows(IllegalArgumentException.class,
                () -> new NiveauTXT.Question("", "int x;", List.of(List.of("a")), ""));
    }
}