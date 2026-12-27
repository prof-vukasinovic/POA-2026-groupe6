package main.view;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingWorker;

import main.controller.ControleurApplication;
import main.model.ResultatExecution;

import java.awt.BorderLayout;

/* Mini éditeur réutilisable : une zone de code, un bouton "Exécuter" et une zone de résultat.
 * Il sert à la fois à l'écran "Compilateur" et aux niveaux de type CODE.
 */
public class EditeurCode extends JPanel {

    private static final long serialVersionUID = 1L;

    private final ControleurApplication controleur;
    private final JTextArea zoneCode;
    private final JTextArea zoneResultat;
    private final BoutonArrondi executer = new BoutonArrondi("Exécuter", Theme.VERT);

    // Ce qui a été exécuté en dernier : sert à savoir si le code a changé depuis.
    private String codeExecute;
    private ResultatExecution dernierResultat;

    public EditeurCode(ControleurApplication controleur, String codeDeDepart, int lignesCode, int lignesResultat) {
        this.controleur = controleur;
        setOpaque(false);
        setLayout(new BorderLayout(0, 12));

        zoneCode = creerZone(codeDeDepart, lignesCode);
        zoneResultat = creerZone("", lignesResultat);
        zoneResultat.setEditable(false);
        executer.addActionListener(e -> executerCode());

        JPanel bas = new JPanel(new BorderLayout(0, 12));
        bas.setOpaque(false);
        bas.add(executer, BorderLayout.NORTH);
        bas.add(avecDefilement(zoneResultat), BorderLayout.CENTER);

        add(avecDefilement(zoneCode), BorderLayout.CENTER);
        add(bas, BorderLayout.SOUTH);
    }

    /* Le résultat du code affiché, ou null s'il n'a pas été exécuté (ou s'il a été modifié depuis). */
    public ResultatExecution getResultat() {
        return zoneCode.getText().equals(codeExecute) ? dernierResultat : null;
    }

    public void setEditable(boolean editable) {
        zoneCode.setEditable(editable);
        executer.setEnabled(editable);
    }

    /* Le programme peut durer plusieurs secondes : SwingWorker le lance en arrière-plan
     * pour que la fenêtre ne se fige pas.
     */
    private void executerCode() {
        String code = zoneCode.getText();
        codeExecute = null;
        executer.setEnabled(false);
        afficher("Exécution en cours...", Theme.TEXTE_DISCRET);

        new SwingWorker<ResultatExecution, Void>() {
            @Override
            protected ResultatExecution doInBackground() throws Exception {
                return controleur.executerCode(code);
            }

            @Override
            protected void done() {
                try {
                    dernierResultat = get();
                    codeExecute = code;
                    String sortie = dernierResultat.sortie();
                    afficher(sortie.isBlank() ? "(le programme n'a rien affiché)" : sortie,
                            dernierResultat.estReussi() ? Theme.VERT : Theme.ROUGE);
                } catch (Exception e) {
                    afficher("Impossible de lancer le code : " + e.getMessage(), Theme.ROUGE);
                }
                executer.setEnabled(true);
            }
        }.execute();
    }

    private void afficher(String texte, java.awt.Color couleur) {
        zoneResultat.setForeground(couleur);
        zoneResultat.setText(texte);
        zoneResultat.setCaretPosition(0);
    }

    private static JTextArea creerZone(String texte, int lignes) {
        JTextArea zone = new JTextArea(texte, lignes, 50);
        zone.setFont(Theme.CODE);
        zone.setForeground(Theme.TEXTE);
        zone.setBackground(Theme.FOND_CODE);
        zone.setCaretColor(Theme.TEXTE);
        zone.setTabSize(4);
        zone.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        return zone;
    }

    private static JScrollPane avecDefilement(JTextArea zone) {
        JScrollPane defilement = new JScrollPane(zone);
        defilement.setBorder(BorderFactory.createLineBorder(Theme.CARTE_CLAIRE));
        return defilement;
    }
}
