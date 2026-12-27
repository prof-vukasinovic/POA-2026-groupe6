package model;

import main.model.*;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NiveauCodeTest {

    private NiveauCode niveau() {
        NiveauCode.Question question = new NiveauCode.Question("Affiche 1 puis 2", "", "1\n2", "");
        return new NiveauCode(1, "Code", "", List.of(question));
    }

    @Test
    void leBonAffichageEstAccepte() {
        assertTrue(niveau().verifier(0, List.of("1\n2")));
    }

    @Test
    void lesEspacesEtRetoursALaLigneEnTropSontIgnores() {
        assertTrue(niveau().verifier(0, List.of("1 \r\n2\r\n")));
    }

    @Test
    void unMauvaisAffichageEstRefuse() {
        assertFalse(niveau().verifier(0, List.of("12")));
        assertFalse(niveau().verifier(0, List.of("")));
    }
}
