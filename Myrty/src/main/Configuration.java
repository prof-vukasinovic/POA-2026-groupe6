package main;

import java.nio.file.Path;

public final class Configuration {

    private Configuration() { }

    public static final int ESSAIS_PAR_NIVEAU = 3;
    public static final int POINTS_PAR_NIVEAU = 10;
    public static final int PSEUDO_LONGUEUR_MIN = 3;
    public static final int PSEUDO_LONGUEUR_MAX = 20;
    public static final int MOT_DE_PASSE_LONGUEUR_MIN = 4;
    public static final int TAILLE_CLASSEMENT = 10;
    public static final int DELAI_MAX_EXECUTION_SECONDES = 5;

    public static final Path DOSSIER_NIVEAUX = Path.of("niveaux");
    public static final Path FICHIER_UTILISATEURS = Path.of("donnees", "utilisateurs.properties");
}
