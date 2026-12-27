package main.view;

import javax.swing.BorderFactory;
import javax.swing.JPanel;

import main.controller.ControleurApplication;

import java.awt.BorderLayout;

/* Écran "Compilateur" : l'élève écrit le programme qu'il veut et l'exécute. */
public class PanneauCompilateur extends JPanel {

    private static final long serialVersionUID = 1L;

    private static final String CODE_DE_DEPART = """
            public class Main {
                public static void main(String[] args) {
                    System.out.println("Bonjour !");
                }
            }
            """;

    public PanneauCompilateur(ControleurApplication controleur) {
        setBackground(Theme.FOND);
        setLayout(new BorderLayout(0, 16));
        setBorder(BorderFactory.createEmptyBorder(24, 32, 24, 32));

        BoutonArrondi retour = new BoutonArrondi("Retour au menu", Theme.CARTE_CLAIRE);
        retour.addActionListener(e -> controleur.afficherMenu());

        add(Theme.etiquette("Compilateur", Theme.TITRE, Theme.JAUNE), BorderLayout.NORTH);
        add(new EditeurCode(controleur, CODE_DE_DEPART, 12, 8), BorderLayout.CENTER);
        add(retour, BorderLayout.SOUTH);
    }
}
