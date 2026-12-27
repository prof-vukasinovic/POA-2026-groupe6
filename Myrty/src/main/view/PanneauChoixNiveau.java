package main.view;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

import main.controller.ControleurApplication;
import main.model.Niveau;
import main.model.Parcours;
import main.model.Utilisateur;

import java.awt.BorderLayout;
import java.awt.GridLayout;

/* Écran où le joueur choisit lui-même son niveau : un bouton par niveau.
 * Les niveaux pas encore débloqués sont affichés mais désactivés.
 */
public class PanneauChoixNiveau extends JPanel {

    private static final long serialVersionUID = 1L;

    private final ControleurApplication controleur;

    public PanneauChoixNiveau(ControleurApplication controleur) {
        this.controleur = controleur;
        setBackground(Theme.FOND);
        setLayout(new BorderLayout(0, 16));
        setBorder(BorderFactory.createEmptyBorder(24, 32, 24, 32));
    }

    public void afficher(Utilisateur utilisateur, Parcours parcours) {
        removeAll();
        add(Theme.etiquette("Choisis ton niveau", Theme.TITRE, Theme.JAUNE), BorderLayout.NORTH);

        PanneauDefilant liste = new PanneauDefilant(new GridLayout(0, 1, 0, 10));
        for (Niveau niveau : parcours.getNiveaux()) {
            liste.add(creerBouton(niveau, utilisateur, parcours));
        }
        JScrollPane defilement = new JScrollPane(liste);
        defilement.setBorder(null);
        defilement.setOpaque(false);
        defilement.getViewport().setOpaque(false);
        add(defilement, BorderLayout.CENTER);

        BoutonArrondi retour = new BoutonArrondi("Retour au menu", Theme.CARTE_CLAIRE);
        retour.addActionListener(e -> controleur.afficherMenu());
        add(retour, BorderLayout.SOUTH);

        revalidate();
        repaint();
    }

    private BoutonArrondi creerBouton(Niveau niveau, Utilisateur utilisateur, Parcours parcours) {
        boolean debloque = parcours.estDebloque(utilisateur, niveau);
        boolean termine = niveau.getNumero() <= utilisateur.getDernierNiveauTermine();
        String etat = termine ? " (terminé)" : debloque ? "" : " (verrouillé)";

        BoutonArrondi bouton = new BoutonArrondi(
                "Niveau " + niveau.getNumero() + " - " + niveau.getTitre() + etat,
                termine ? Theme.VERT : Theme.ACCENT);
        bouton.setEnabled(debloque);
        bouton.addActionListener(e -> controleur.lancerNiveau(niveau));
        return bouton;
    }
}
