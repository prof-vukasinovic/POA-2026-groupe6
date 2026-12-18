package persistence;

import main.model.Niveau;
import main.model.Parcours;
import main.persistence.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DepotNiveauxFichierTest {

    private static final String QCM = "TYPE: QCM\nTITRE: Niveau\n---\nQUESTION: Q\nOPTION: a\nOPTION: b\nBONNE: 1\n";

    private DepotNiveauxFichier depot(Path dossier) {
        return new DepotNiveauxFichier(dossier, new AnalyseurNiveau());
    }

    private void ecrire(Path dossier, String nom, String contenu) throws IOException {
        Files.writeString(dossier.resolve(nom), contenu, StandardCharsets.UTF_8);
    }

    @Test
    void lesNumerosViennentDesNomsDeFichiersEtSontRangesNumeriquement(@TempDir Path dossier) throws Exception {
        ecrire(dossier, "niveau10.txt", QCM);
        ecrire(dossier, "niveau2.txt", QCM);
        ecrire(dossier, "niveau01.txt", QCM);
        List<Niveau> niveaux = depot(dossier).chargerTous();
        assertEquals(3, niveaux.size());
        // Le Parcours range par numéro : 1, 2, puis 10 (et non 1, 10, 2 comme l'ordre alphabétique).
        assertEquals(List.of(1, 2, 10), new Parcours(niveaux).getNiveaux().stream().map(Niveau::getNumero).toList());
    }

    @Test
    void lesAutresFichiersSontIgnores(@TempDir Path dossier) throws Exception {
        ecrire(dossier, "niveau1.txt", QCM);
        ecrire(dossier, "notes.txt", "n'importe quoi");
        ecrire(dossier, "niveau2.bak", "n'importe quoi");
        assertEquals(1, depot(dossier).chargerTous().size());
    }

    @Test
    void unDossierInexistantDonneUneListeVide(@TempDir Path dossier) throws Exception {
        assertTrue(depot(dossier.resolve("absent")).chargerTous().isEmpty());
    }

    @Test
    void uneErreurDeFormatIndiqueLeNomDuFichier(@TempDir Path dossier) throws Exception {
        ecrire(dossier, "niveau1.txt", QCM);
        ecrire(dossier, "niveau2.txt", "TYPE: QCM\nTITRE: cassé\n");
        FormatNiveauException e = assertThrows(FormatNiveauException.class, () -> depot(dossier).chargerTous());
        assertTrue(e.getMessage().startsWith("niveau2.txt"));
    }

    @Test
    void lesAccentsSontLusEnUtf8(@TempDir Path dossier) throws Exception {
        ecrire(dossier, "niveau1.txt", QCM.replace("Niveau", "Élève très motivé"));
        assertEquals("Élève très motivé", depot(dossier).chargerTous().get(0).getTitre());
    }
}