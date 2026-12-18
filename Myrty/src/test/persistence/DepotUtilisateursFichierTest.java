package persistence;

import main.model.Utilisateur;
import main.persistence.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DepotUtilisateursFichierTest {

    @Test
    void unFichierAbsentDonneUnDepotVide(@TempDir Path dossier) {
        DepotUtilisateursFichier depot = new DepotUtilisateursFichier(dossier.resolve("u.properties"));
        assertTrue(depot.tous().isEmpty());
    }

    @Test
    void lesComptesSurviventAuRedemarrage(@TempDir Path dossier) {
        Path fichier = dossier.resolve("sous-dossier").resolve("u.properties");
        new DepotUtilisateursFichier(fichier).enregistrer(new Utilisateur("Alice", "secret", 3, 30));

        Utilisateur relu = new DepotUtilisateursFichier(fichier).trouver("Alice").orElseThrow();
        assertEquals("Alice", relu.getPseudo());
        assertEquals("secret", relu.getMotDePasse());
        assertEquals(3, relu.getDernierNiveauTermine());
        assertEquals(30, relu.getScore());
    }

    @Test
    void lePseudoEstInsensibleALaCasse(@TempDir Path dossier) {
        DepotUtilisateursFichier depot = new DepotUtilisateursFichier(dossier.resolve("u.properties"));
        depot.enregistrer(new Utilisateur("Alice", "x"));
        assertTrue(depot.trouver("aLiCe").isPresent());
    }

    @Test
    void lesCaracteresSpeciauxDesMotsDePasseSontConserves(@TempDir Path dossier) {
        Path fichier = dossier.resolve("u.properties");
        String motDePasse = "é=a:b\\c #!d e";
        new DepotUtilisateursFichier(fichier).enregistrer(new Utilisateur("bob", motDePasse));
        assertEquals(motDePasse, new DepotUtilisateursFichier(fichier).trouver("bob").orElseThrow().getMotDePasse());
    }

    @Test
    void uneMiseAJourRemplaceLeCompteExistant(@TempDir Path dossier) {
        Path fichier = dossier.resolve("u.properties");
        DepotUtilisateursFichier depot = new DepotUtilisateursFichier(fichier);
        Utilisateur alice = new Utilisateur("alice", "x");
        depot.enregistrer(alice);
        alice.enregistrerReussite(1, 10);
        depot.enregistrer(alice);

        DepotUtilisateursFichier relu = new DepotUtilisateursFichier(fichier);
        assertEquals(1, relu.tous().size());
        assertEquals(10, relu.trouver("alice").orElseThrow().getScore());
    }
}