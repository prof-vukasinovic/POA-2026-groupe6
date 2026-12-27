

import java.io.UncheckedIOException;
import java.util.List;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

import main.Configuration;
import main.controller.ControleurApplication;
import main.model.Niveau;
import main.model.Parcours;
import main.persistence.AnalyseurNiveau;
import main.persistence.DepotNiveauxFichier;
import main.persistence.DepotUtilisateurs;
import main.persistence.DepotUtilisateursFichier;
import main.persistence.FormatNiveauException;
import main.service.EncodeurEnClair;
import main.service.ServiceClassement;
import main.service.ServiceCompilateur;
import main.service.ServiceCompte;
import main.view.FenetrePrincipale;

public class Main {

    public static void main(String[] args) {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        // Toute interface Swing doit être créée dans le thread dédié (EDT), comme dans BABA.
        SwingUtilities.invokeLater(Main::demarrer);
    }

    private static void demarrer() {
        try {
            // Modèle + persistance
            List<Niveau> niveaux = new DepotNiveauxFichier(Configuration.DOSSIER_NIVEAUX, new AnalyseurNiveau())
                    .chargerTous();
            Parcours parcours = new Parcours(niveaux);
            DepotUtilisateurs depot = new DepotUtilisateursFichier(Configuration.FICHIER_UTILISATEURS);

            // Services et contrôleur
            ServiceCompte serviceCompte = new ServiceCompte(depot, new EncodeurEnClair());
            ServiceClassement serviceClassement = new ServiceClassement(depot);
            ServiceCompilateur serviceCompilateur = new ServiceCompilateur(Configuration.DELAI_MAX_EXECUTION_SECONDES);
            ControleurApplication controleur = new ControleurApplication(serviceCompte, serviceClassement,
                    serviceCompilateur, parcours);

            // Vue, puis on relie le contrôleur à la vue et on démarre
            FenetrePrincipale fenetre = new FenetrePrincipale(controleur);
            controleur.setVue(fenetre);
            controleur.demarrer();
            fenetre.setVisible(true);

            if (parcours.estVide()) {
                fenetre.afficherMessage("Aucun niveau trouvé dans le dossier « "
                        + Configuration.DOSSIER_NIVEAUX.toAbsolutePath() + " ».");
            }
        } catch (FormatNiveauException | IllegalArgumentException | UncheckedIOException e) {
            JOptionPane.showMessageDialog(null, "Impossible de démarrer Myrty :\n" + e.getMessage(),
                    "Erreur au démarrage", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
    }
}