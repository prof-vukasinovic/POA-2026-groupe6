package model;

import main.model.*;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UtilisateurTest {

    @Test
    void unNouveauCompteCommenceAZero() {
        Utilisateur u = new Utilisateur("alice", "mdp");
        assertEquals(0, u.getDernierNiveauTermine());
        assertEquals(0, u.getScore());
    }

    @Test
    void laPremiereReussiteDonneDesPointsEtFaitProgresser() {
        Utilisateur u = new Utilisateur("alice", "mdp");
        assertTrue(u.enregistrerReussite(1, 10));
        assertEquals(1, u.getDernierNiveauTermine());
        assertEquals(10, u.getScore());
    }

    @Test
    void rejouerUnNiveauDejaTermineNeDonnePasDePoints() {
        Utilisateur u = new Utilisateur("alice", "mdp", 3, 30);
        assertFalse(u.enregistrerReussite(2, 10));
        assertEquals(3, u.getDernierNiveauTermine());
        assertEquals(30, u.getScore());
    }

    @Test
    void laProgressionNeRecuLeJamais() {
        Utilisateur u = new Utilisateur("alice", "mdp", 5, 50);
        u.enregistrerReussite(1, 10);
        assertEquals(5, u.getDernierNiveauTermine());
    }
}