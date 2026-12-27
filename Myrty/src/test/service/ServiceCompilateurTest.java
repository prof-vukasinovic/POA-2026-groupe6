package service;

import main.model.ResultatExecution;
import main.model.ResultatExecution.Etat;
import main.service.ServiceCompilateur;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ServiceCompilateurTest {

    private final ServiceCompilateur service = new ServiceCompilateur(3);

    private ResultatExecution executer(String instructions) throws Exception {
        return service.executer("public class Main {\n"
                + "public static void main(String[] args) {\n"
                + instructions + "\n}\n}");
    }

    @Test
    void afficheLaSortieDuProgramme() throws Exception {
        ResultatExecution resultat = executer("System.out.println(\"Réussi\");");
        assertTrue(resultat.estReussi());
        assertTrue(resultat.sortie().contains("Réussi"));
    }

    @Test
    void indiqueLaLigneDeLErreurDeCompilation() throws Exception {
        ResultatExecution resultat = executer("int x = 5");
        assertEquals(Etat.ERREUR_COMPILATION, resultat.etat());
        assertTrue(resultat.sortie().contains("Ligne 3"));
    }

    @Test
    void signaleUneErreurPendantLExecution() throws Exception {
        ResultatExecution resultat = executer("int zero = 0; System.out.println(1 / zero);");
        assertEquals(Etat.ERREUR_EXECUTION, resultat.etat());
        assertTrue(resultat.sortie().contains("ArithmeticException"));
    }

    @Test
    void arreteUneBoucleInfinie() throws Exception {
        assertEquals(Etat.TEMPS_DEPASSE, executer("while (true) { }").etat());
    }
}
