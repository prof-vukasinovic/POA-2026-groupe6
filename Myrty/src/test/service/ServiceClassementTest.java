package service;

import main.model.Utilisateur;
import main.service.*;
import persistence.DepotUtilisateursMemoire;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;

class ServiceClassementTest {

    @Test
    void leClassementEstTrieParScoreDecroissantPuisParPseudo() {
        DepotUtilisateursMemoire depot = new DepotUtilisateursMemoire();
        depot.enregistrer(new Utilisateur("zoe", "x", 2, 20));
        depot.enregistrer(new Utilisateur("alice", "x", 2, 20));
        depot.enregistrer(new Utilisateur("bob", "x", 5, 50));
        depot.enregistrer(new Utilisateur("carl", "x", 0, 0));

        List<String> pseudos = new ServiceClassement(depot).meilleurs(3).stream().map(Utilisateur::getPseudo).toList();
        assertEquals(List.of("bob", "alice", "zoe"), pseudos);
    }

    @Test
    void leClassementNeDepassePasLeNombreDemande() {
        DepotUtilisateursMemoire depot = new DepotUtilisateursMemoire();
        depot.enregistrer(new Utilisateur("a1", "x"));
        assertEquals(1, new ServiceClassement(depot).meilleurs(10).size());
    }
}