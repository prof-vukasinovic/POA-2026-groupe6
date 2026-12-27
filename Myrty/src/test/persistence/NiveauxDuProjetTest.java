package persistence;

import main.Configuration;
import main.model.Niveau;
import main.persistence.AnalyseurNiveau;
import main.persistence.DepotNiveauxFichier;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

/* Vérifie les VRAIS fichiers du dossier niveaux : un seul fichier mal écrit empêche Myrty de démarrer. */
class NiveauxDuProjetTest {

    private List<Niveau> niveaux() throws Exception {
        return new DepotNiveauxFichier(Configuration.DOSSIER_NIVEAUX, new AnalyseurNiveau()).chargerTous();
    }

    @Test
    void tousLesNiveauxSontBienEcrits() throws Exception {
        // Si un fichier est mal écrit, chargerTous() lance une exception et le test échoue.
        assertFalse(niveaux().isEmpty());
    }

    @Test
    void lesNumerosSeSuiventSansTrou() throws Exception {
        List<Niveau> niveaux = niveaux();
        for (int i = 0; i < niveaux.size(); i++) {
            assertEquals(i + 1, niveaux.get(i).getNumero());
        }
    }
}
