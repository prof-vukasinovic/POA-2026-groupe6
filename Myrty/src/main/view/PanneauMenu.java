package main.view;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;

import main.controller.ControleurApplication;
import main.model.Niveau;
import main.model.Parcours;
import main.model.Utilisateur;

import java.awt.BorderLayout;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.util.Optional;

/* Page initiale après connexion.
 * Elle est reconstruite à chaque affichage pour refléter la progression et le score à jour.
 */
public class PanneauMenu extends JPanel {

    private static final long serialVersionUID = 1L;

    private final ControleurApplication controleur;

    public PanneauMenu(ControleurApplication controleur) {
        this.controleur = controleur;
        setBackground(Theme.FOND);
        setLayout(new BorderLayout());
    }

    public void afficher(Utilisateur utilisateur, Parcours parcours) {
        removeAll();

        // Bandeau du haut : nom du joueur et score
        JPanel haut = new JPanel(new BorderLayout());
        haut.setOpaque(false);
        haut.setBorder(BorderFactory.createEmptyBorder(24, 32, 0, 32));
        haut.add(Theme.etiquette("Bonjour, " + utilisateur.getPseudo() + " !", Theme.SOUS_TITRE, Theme.TEXTE),
                BorderLayout.WEST);
        haut.add(Theme.etiquette("Score : " + utilisateur.getScore() + " pts", Theme.SOUS_TITRE, Theme.JAUNE),
                BorderLayout.EAST);
        add(haut, BorderLayout.NORTH);

        // Carte centrale : les choix
        PanneauCarte carte = new PanneauCarte(new BorderLayout(0, 18), Theme.CARTE, 28);
        carte.setBorder(BorderFactory.createEmptyBorder(24, 48, 24, 48));

        JPanel entete = new JPanel(new GridLayout(0, 1, 0, 4));
        entete.setOpaque(false);
        JLabel avatar = Theme.etiquette(utilisateur.getAvatar(), Theme.TITRE, Theme.TEXTE);
        avatar.setHorizontalAlignment(JLabel.CENTER);
        if (utilisateur.getCouleur().equals("rouge")) avatar.setForeground(java.awt.Color.RED);
        if (utilisateur.getCouleur().equals("vert")) avatar.setForeground(java.awt.Color.GREEN);
        if (utilisateur.getCouleur().equals("violet")) avatar.setForeground(java.awt.Color.MAGENTA);
        if (utilisateur.getCouleur().equals("orange")) avatar.setForeground(java.awt.Color.ORANGE);
        if (utilisateur.getCouleur().equals("jaune")) avatar.setForeground(java.awt.Color.YELLOW);
        if (utilisateur.getCouleur().equals("bleu")) avatar.setForeground(java.awt.Color.CYAN);
        entete.add(avatar);
        JLabel titre = Theme.etiquette("Myrty", Theme.TITRE, Theme.JAUNE);
        titre.setHorizontalAlignment(JLabel.CENTER);
        entete.add(titre);
        JLabel avancement = Theme.etiquette("Niveaux terminés : " + parcours.nombreNiveauxTermines(utilisateur)
                + " / " + parcours.getNombreNiveaux(), Theme.TEXTE_NORMAL, Theme.TEXTE_DISCRET);
        avancement.setHorizontalAlignment(JLabel.CENTER);
        entete.add(avancement);
        carte.add(entete, BorderLayout.NORTH);

        JPanel boutons = new JPanel(new GridLayout(0, 1, 0, 8));
        boutons.setOpaque(false);

        Optional<Niveau> aReprendre = parcours.niveauAReprendre(utilisateur);
        String verbe = utilisateur.getDernierNiveauTermine() == 0 ? "Commencer" : "Reprendre";
        BoutonArrondi reprendre = aReprendre
                .map(n -> new BoutonArrondi(verbe + " : niveau " + n.getNumero() + " - " + n.getTitre(), Theme.ACCENT))
                .orElseGet(() -> new BoutonArrondi(parcours.estVide() ? "Aucun niveau disponible"
                        : "Tous les niveaux sont terminés !", Theme.ACCENT));
        reprendre.setEnabled(aReprendre.isPresent());
        reprendre.addActionListener(e -> controleur.reprendre());
        boutons.add(reprendre);

        BoutonArrondi debut = new BoutonArrondi("Revenir au début", Theme.CARTE_CLAIRE);
        debut.setEnabled(!parcours.estVide());
        debut.addActionListener(e -> controleur.recommencerAuDebut());
        boutons.add(debut);

        BoutonArrondi choisir = new BoutonArrondi("Choisir un niveau", Theme.CARTE_CLAIRE);
        choisir.setEnabled(!parcours.estVide());
        choisir.addActionListener(e -> controleur.afficherChoixNiveau());
        boutons.add(choisir);

        BoutonArrondi classement = new BoutonArrondi("Classement", Theme.CARTE_CLAIRE);
        classement.addActionListener(e -> controleur.afficherClassement());
        boutons.add(classement);

        BoutonArrondi compilateur = new BoutonArrondi("Compilateur", Theme.CARTE_CLAIRE);
        compilateur.addActionListener(e -> controleur.afficherCompilateur());
        boutons.add(compilateur);

        BoutonArrondi changerAvatar = new BoutonArrondi("Changer d'avatar", Theme.CARTE_CLAIRE);
        changerAvatar.addActionListener(e -> controleur.changerAvatar());
        boutons.add(changerAvatar);
        BoutonArrondi changerCouleur = new BoutonArrondi("Couleur : " + utilisateur.getCouleur(), Theme.CARTE_CLAIRE);
        changerCouleur.addActionListener(e -> controleur.changerCouleur());
        boutons.add(changerCouleur);

        BoutonArrondi deconnexion = new BoutonArrondi("Se déconnecter", Theme.CARTE_CLAIRE);
        deconnexion.addActionListener(e -> controleur.deconnecter());
        boutons.add(deconnexion);

        carte.add(boutons, BorderLayout.CENTER);

        JPanel centre = new JPanel(new GridBagLayout());
        centre.setOpaque(false);
        centre.add(carte);
        add(centre, BorderLayout.CENTER);

        revalidate();
        repaint();
    }
}
