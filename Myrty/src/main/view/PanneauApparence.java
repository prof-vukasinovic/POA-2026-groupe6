package main.view;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;

import main.controller.ControleurApplication;
import main.model.Utilisateur;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridBagLayout;
import java.awt.GridLayout;

/* Menu d'apparence : avatar, couleur de l'avatar, thème clair/sombre,
 * couleur d'accent et taille du texte.
 * Reconstruit à chaque affichage pour refléter les réglages actuels de Theme.
 */
public class PanneauApparence extends JPanel {

    private static final long serialVersionUID = 1L;

    private final ControleurApplication controleur;
    private Utilisateur utilisateur;

    public PanneauApparence(ControleurApplication controleur) {
        this.controleur = controleur;
        setLayout(new BorderLayout());
    }

    public void afficher(Utilisateur utilisateur) {
        this.utilisateur = utilisateur;
        setBackground(Theme.FOND);
        removeAll();

        PanneauCarte carte = new PanneauCarte(new BorderLayout(0, 18), Theme.CARTE, 28);
        carte.setBorder(BorderFactory.createEmptyBorder(32, 48, 32, 48));

        JLabel titre = Theme.etiquette("Apparence", Theme.TITRE, Theme.JAUNE);
        titre.setHorizontalAlignment(JLabel.CENTER);
        carte.add(titre, BorderLayout.NORTH);

        JPanel contenu = new JPanel(new GridLayout(0, 1, 0, 12));
        contenu.setOpaque(false);

        // Avatar et sa couleur
        JLabel avatar = Theme.etiquette(utilisateur.getAvatar(), Theme.TITRE, Theme.TEXTE);
        avatar.setHorizontalAlignment(JLabel.CENTER);
        if (utilisateur.getCouleur().equals("rouge")) avatar.setForeground(Color.RED);
        if (utilisateur.getCouleur().equals("vert")) avatar.setForeground(Color.GREEN);
        if (utilisateur.getCouleur().equals("violet")) avatar.setForeground(Color.MAGENTA);
        if (utilisateur.getCouleur().equals("orange")) avatar.setForeground(Color.ORANGE);
        if (utilisateur.getCouleur().equals("jaune")) avatar.setForeground(Color.YELLOW);
        if (utilisateur.getCouleur().equals("bleu")) avatar.setForeground(Color.CYAN);
        contenu.add(avatar);

        JPanel ligneAvatar = new JPanel(new GridLayout(1, 0, 12, 0));
        ligneAvatar.setOpaque(false);
        BoutonArrondi changerAvatar = new BoutonArrondi("Changer d'avatar", Theme.CARTE_CLAIRE);
        changerAvatar.addActionListener(e -> controleur.changerAvatar());
        ligneAvatar.add(changerAvatar);
        BoutonArrondi changerCouleur = new BoutonArrondi("Couleur : " + utilisateur.getCouleur(), Theme.CARTE_CLAIRE);
        changerCouleur.addActionListener(e -> controleur.changerCouleur());
        ligneAvatar.add(changerCouleur);
        contenu.add(ligneAvatar);

        // Thème clair / sombre
        contenu.add(Theme.etiquette("Thème", Theme.SOUS_TITRE, Theme.TEXTE));
        JPanel ligneTheme = new JPanel(new GridLayout(1, 0, 12, 0));
        ligneTheme.setOpaque(false);
        BoutonArrondi sombre = new BoutonArrondi((Theme.themeClair ? "" : "✓ ") + "Sombre",
                Theme.themeClair ? Theme.CARTE_CLAIRE : Theme.ACCENT);
        sombre.addActionListener(e -> {
            Theme.appliquerTheme(false);
            controleur.sauvegarderApparence();
            afficher(this.utilisateur);
        });
        ligneTheme.add(sombre);
        BoutonArrondi clair = new BoutonArrondi((Theme.themeClair ? "✓ " : "") + "Clair",
                Theme.themeClair ? Theme.ACCENT : Theme.CARTE_CLAIRE);
        clair.addActionListener(e -> {
            Theme.appliquerTheme(true);
            controleur.sauvegarderApparence();
            afficher(this.utilisateur);
        });
        ligneTheme.add(clair);
        contenu.add(ligneTheme);

        // Couleur d'accent
        contenu.add(Theme.etiquette("Couleur d'accent", Theme.SOUS_TITRE, Theme.TEXTE));
        JPanel ligneAccent = new JPanel(new GridLayout(1, 0, 12, 0));
        ligneAccent.setOpaque(false);
        ligneAccent.add(boutonAccent("Violet", new Color(0x6C5CE7)));
        ligneAccent.add(boutonAccent("Bleu", new Color(0x0984E3)));
        ligneAccent.add(boutonAccent("Vert", new Color(0x00B894)));
        ligneAccent.add(boutonAccent("Orange", new Color(0xE17055)));
        contenu.add(ligneAccent);

        // Taille du texte
        contenu.add(Theme.etiquette("Taille du texte", Theme.SOUS_TITRE, Theme.TEXTE));
        JPanel ligneTaille = new JPanel(new GridLayout(1, 0, 12, 0));
        ligneTaille.setOpaque(false);
        ligneTaille.add(boutonTaille("Petit", 0.85));
        ligneTaille.add(boutonTaille("Normal", 1.0));
        ligneTaille.add(boutonTaille("Grand", 1.2));
        contenu.add(ligneTaille);

        // Retour
        BoutonArrondi retour = new BoutonArrondi("Retour au menu", Theme.ACCENT);
        retour.addActionListener(e -> controleur.afficherMenu());
        contenu.add(retour);

        carte.add(contenu, BorderLayout.CENTER);

        JPanel centre = new JPanel(new GridBagLayout());
        centre.setOpaque(false);
        centre.add(carte);
        add(centre, BorderLayout.CENTER);

        revalidate();
        repaint();
    }

    private BoutonArrondi boutonAccent(String nom, Color couleur) {
        String texte = (Theme.nomAccent.equals(nom) ? "✓ " : "") + nom;
        BoutonArrondi bouton = new BoutonArrondi(texte, couleur);
        bouton.addActionListener(e -> {
            Theme.changerAccent(nom, couleur);
            controleur.sauvegarderApparence();
            afficher(utilisateur);
        });
        return bouton;
    }

    private BoutonArrondi boutonTaille(String nom, double echelle) {
        boolean actif = Math.abs(Theme.echelleTexte - echelle) < 0.01;
        BoutonArrondi bouton = new BoutonArrondi((actif ? "✓ " : "") + nom,
                actif ? Theme.ACCENT : Theme.CARTE_CLAIRE);
        bouton.addActionListener(e -> {
            Theme.changerTailleTexte(echelle);
            controleur.sauvegarderApparence();
            afficher(utilisateur);
        });
        return bouton;
    }
}