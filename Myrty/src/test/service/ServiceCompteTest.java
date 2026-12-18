package service;

import main.model.Utilisateur;
import main.service.*;
import persistence.DepotUtilisateursMemoire;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ServiceCompteTest {

    private DepotUtilisateursMemoire depot;
    private ServiceCompte service;

    @BeforeEach
    void preparer() {
        depot = new DepotUtilisateursMemoire();
        service = new ServiceCompte(depot, new EncodeurEnClair());
    }

    @Test
    void creerUnCompteEnregistreUnNouveauJoueur() throws Exception {
        Utilisateur u = service.creerCompte("  alice ", "secret");
        assertEquals("alice", u.getPseudo());
        assertEquals(0, u.getScore());
        assertTrue(depot.trouver("alice").isPresent());
    }

    @Test
    void unPseudoDejaPrisEstRefuseMemeAvecUneCasseDifferente() throws Exception {
        service.creerCompte("alice", "secret");
        assertThrows(CompteException.class, () -> service.creerCompte("ALICE", "autre1"));
    }

    @Test
    void lesPseudosInvalidesSontRefuses() {
        assertThrows(CompteException.class, () -> service.creerCompte("ab", "secret"));
        assertThrows(CompteException.class, () -> service.creerCompte("a".repeat(21), "secret"));
        assertThrows(CompteException.class, () -> service.creerCompte("al ice", "secret"));
        assertThrows(CompteException.class, () -> service.creerCompte("al;ice", "secret"));
        assertThrows(CompteException.class, () -> service.creerCompte(null, "secret"));
    }

    @Test
    void unMotDePasseTropCourtEstRefuse() {
        assertThrows(CompteException.class, () -> service.creerCompte("alice", "abc"));
        assertThrows(CompteException.class, () -> service.creerCompte("alice", null));
    }

    @Test
    void connexionAvecLesBonsIdentifiants() throws Exception {
        service.creerCompte("alice", "secret");
        assertEquals("alice", service.connecter("Alice", "secret").getPseudo());
    }

    @Test
    void connexionRefuseeAvecUnMauvaisMotDePasseOuUnPseudoInconnu() throws Exception {
        service.creerCompte("alice", "secret");
        assertThrows(CompteException.class, () -> service.connecter("alice", "faux"));
        assertThrows(CompteException.class, () -> service.connecter("inconnu", "secret"));
    }

    @Test
    void unEncodeurDifferentChangeLeStockageSansToucherAuService() throws Exception {
        EncodeurMotDePasse inverse = new EncodeurMotDePasse() {
            @Override
            public String encoder(String motDePasse) {
                return new StringBuilder(motDePasse).reverse().toString();
            }

            @Override
            public boolean correspond(String motDePasse, String valeurStockee) {
                return encoder(motDePasse).equals(valeurStockee);
            }
        };
        ServiceCompte service2 = new ServiceCompte(depot, inverse);
        service2.creerCompte("alice", "abcd");
        assertEquals("dcba", depot.trouver("alice").orElseThrow().getMotDePasse());
        assertEquals("alice", service2.connecter("alice", "abcd").getPseudo());
    }
}