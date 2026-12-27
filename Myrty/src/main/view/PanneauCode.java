package main.view;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;

import main.controller.ControleurApplication;
import main.model.NiveauCode;
import main.model.ResultatExecution;

import java.awt.Component;
import java.util.List;

/* Question d'un niveau CODE : l'élève écrit un programme et l'exécute avant de valider. */
public class PanneauCode extends JPanel implements PanneauQuestion {

    private static final long serialVersionUID = 1L;

    private final EditeurCode editeur;

    public PanneauCode(NiveauCode.Question question, ControleurApplication controleur) {
        setOpaque(false);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        ajouter(Theme.paragraphe(question.consigne(), Theme.LARGEUR_COLONNE, Theme.ENONCE, Theme.TEXTE));
        ajouter(Theme.paragraphe("Clique sur « Exécuter » pour tester ton programme. Quand il marche, clique sur « Valider ».",
                Theme.LARGEUR_COLONNE, Theme.PETIT, Theme.TEXTE_DISCRET));

        editeur = new EditeurCode(controleur, question.codeDeDepart(), 9, 4);
        editeur.setAlignmentX(Component.LEFT_ALIGNMENT);
        add(editeur);
    }

    private void ajouter(JLabel texte) {
        texte.setAlignmentX(Component.LEFT_ALIGNMENT);
        add(texte);
        add(Box.createVerticalStrut(12));
    }

    @Override
    public JComponent composant() {
        return this;
    }

    /* Tant que le programme ne marche pas, valider ne coûte aucun essai. */
    @Override
    public boolean aUneReponse() {
        ResultatExecution resultat = editeur.getResultat();
        return resultat != null && resultat.estReussi();
    }

    @Override
    public List<String> getReponses() {
        return List.of(editeur.getResultat().sortie());
    }

    @Override
    public void setEditable(boolean editable) {
        editeur.setEditable(editable);
    }
}
