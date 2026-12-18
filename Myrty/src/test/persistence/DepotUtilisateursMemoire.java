package persistence;

import main.model.Utilisateur;
import main.persistence.*;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/* Dépôt de comptes en mémoire, pour tester les services sans toucher au disque. */
public class DepotUtilisateursMemoire implements DepotUtilisateurs {

    private final Map<String, Utilisateur> comptes = new LinkedHashMap<>();
    private int nombreEnregistrements;

    @Override
    public Optional<Utilisateur> trouver(String pseudo) {
        return Optional.ofNullable(comptes.get(pseudo.toLowerCase(Locale.ROOT)));
    }

    @Override
    public void enregistrer(Utilisateur utilisateur) {
        comptes.put(utilisateur.getPseudo().toLowerCase(Locale.ROOT), utilisateur);
        nombreEnregistrements++;
    }

    @Override
    public List<Utilisateur> tous() {
        return new ArrayList<>(comptes.values());
    }

    public int getNombreEnregistrements() {
        return nombreEnregistrements;
    }
}