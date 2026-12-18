package model;

import main.model.*;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ParcoursTest {

    private final Niveau n1 = NiveauxDeTest.qcm(1, 1);
    private final Niveau n2 = NiveauxDeTest.qcm(2, 1);
    private final Niveau n10 = NiveauxDeTest.qcm(10, 1);

    @Test
    void lesNiveauxSontRangesParNumero() {
        Parcours parcours = new Parcours(List.of(n10, n1, n2));
        assertEquals(List.of(1, 2, 10), parcours.getNiveaux().stream().map(Niveau::getNumero).toList());
    }

    @Test
    void deuxNiveauxAvecLeMemeNumeroSontRefuses() {
        assertThrows(IllegalArgumentException.class,
                () -> new Parcours(List.of(n1, NiveauxDeTest.qcm(1, 2))));
    }

    @Test
    void unNouveauJoueurReprendAuPremierNiveau() {
        Parcours parcours = new Parcours(List.of(n1, n2));
        assertEquals(1, parcours.niveauAReprendre(new Utilisateur("a", "b")).orElseThrow().getNumero());
    }

    @Test
    void onReprendAuNiveauSuivantLeDernierTermine() {
        Parcours parcours = new Parcours(List.of(n1, n2, n10));
        assertEquals(10, parcours.niveauAReprendre(new Utilisateur("a", "b", 2, 20)).orElseThrow().getNumero());
    }

    @Test
    void quandToutEstTermineIlNyAPlusRienAReprendre() {
        Parcours parcours = new Parcours(List.of(n1, n2));
        assertTrue(parcours.niveauAReprendre(new Utilisateur("a", "b", 2, 20)).isEmpty());
    }

    @Test
    void lesNiveauxSeDebloquentDansLOrdre() {
        Parcours parcours = new Parcours(List.of(n1, n2, n10));
        Utilisateur u = new Utilisateur("a", "b", 1, 10);
        assertTrue(parcours.estDebloque(u, n1));   // déjà terminé
        assertTrue(parcours.estDebloque(u, n2));   // le prochain
        assertFalse(parcours.estDebloque(u, n10)); // pas encore
    }

    @Test
    void onCompteLesNiveauxTermines() {
        Parcours parcours = new Parcours(List.of(n1, n2, n10));
        assertEquals(2L, parcours.nombreNiveauxTermines(new Utilisateur("a", "b", 2, 20)));
    }

    @Test
    void unParcoursPeutEtreVide() {
        Parcours parcours = new Parcours(List.of());
        assertTrue(parcours.estVide());
        assertTrue(parcours.premier().isEmpty());
    }
}