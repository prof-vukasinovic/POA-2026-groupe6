package model;

import main.model.*;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

class NormalisateurCodeTest {

    @Test
    void lesEspacesEnTropEtLesRetoursALaLigneSontIgnores() {
        assertEquals(NormalisateurCode.normaliser("int x = 5;"),
                NormalisateurCode.normaliser("  int   x=5 ;\n"));
    }

    @Test
    void lesAppelsDeMethodesSontToleres() {
        assertEquals(NormalisateurCode.normaliser("System.out.println(\"a\");"),
                NormalisateurCode.normaliser("System . out.println( \"a\" ) ;"));
    }

    @Test
    void unEspaceEntreDeuxMotsEstObligatoire() {
        assertNotEquals(NormalisateurCode.normaliser("int x = 5;"), NormalisateurCode.normaliser("intx = 5;"));
    }

    @Test
    void laCasseCompte() {
        assertNotEquals(NormalisateurCode.normaliser("System.out"), NormalisateurCode.normaliser("system.out"));
    }

    @Test
    void nullDonneUnTexteVide() {
        assertEquals("", NormalisateurCode.normaliser(null));
    }
}