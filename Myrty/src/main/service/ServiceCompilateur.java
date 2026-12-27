package main.service;

import main.model.ResultatExecution;
import main.model.ResultatExecution.Etat;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import javax.tools.Diagnostic;
import javax.tools.DiagnosticCollector;
import javax.tools.JavaCompiler;
import javax.tools.JavaFileObject;
import javax.tools.StandardJavaFileManager;
import javax.tools.ToolProvider;

/**
 * Compile et exécute le code écrit par l'élève. Ne contient aucun code Swing.
 *
 * 1. on écrit le code dans un fichier Main.java, dans un dossier temporaire
 * 2. on le compile avec le compilateur fourni par le JDK
 * 3. on le lance dans un programme Java séparé, arrêté s'il dure trop longtemps
 *
 * Le code de l'élève doit donc contenir une classe appelée Main.
 */
public class ServiceCompilateur {

    private static final int TAILLE_MAX_SORTIE = 10_000;

    private final int delaiMaxSecondes;

    public ServiceCompilateur(int delaiMaxSecondes) {
        this.delaiMaxSecondes = delaiMaxSecondes;
    }

    public ResultatExecution executer(String code) throws IOException, InterruptedException {
        Path dossier = Files.createTempDirectory("myrty");
        try {
            Path source = dossier.resolve("Main.java");
            Files.writeString(source, code);

            String erreurs = compiler(source, dossier);
            if (!erreurs.isEmpty()) {
                return new ResultatExecution(Etat.ERREUR_COMPILATION, erreurs);
            }
            return lancer(dossier);
        } finally {
            supprimer(dossier);
        }
    }

    /** Renvoie les erreurs de compilation, ou un texte vide si tout va bien. */
    private String compiler(Path source, Path dossier) throws IOException {
        JavaCompiler compilateur = ToolProvider.getSystemJavaCompiler();
        if (compilateur == null) {
            throw new IOException("Aucun compilateur trouvé : il faut un JDK, pas seulement un JRE.");
        }
        DiagnosticCollector<JavaFileObject> diagnostics = new DiagnosticCollector<>();
        try (StandardJavaFileManager fichiers =
                     compilateur.getStandardFileManager(diagnostics, null, StandardCharsets.UTF_8)) {
            compilateur.getTask(null, fichiers, diagnostics, List.of("-d", dossier.toString()),
                    null, fichiers.getJavaFileObjects(source)).call();
        }
        return diagnostics.getDiagnostics().stream()
                .filter(d -> d.getKind() == Diagnostic.Kind.ERROR)
                .map(d -> "Ligne " + d.getLineNumber() + " : " + d.getMessage(Locale.FRENCH))
                .collect(Collectors.joining("\n"));
    }

    /** Lance la classe Main dans un autre processus : une boucle infinie ne bloque pas Myrty. */
    private ResultatExecution lancer(Path dossier) throws IOException, InterruptedException {
        Path sortie = dossier.resolve("sortie.txt");
        Path entreeVide = Files.createFile(dossier.resolve("entree.txt"));
        String java = Path.of(System.getProperty("java.home"), "bin", "java").toString();

        Process processus = new ProcessBuilder(java, "-Xmx128m", "-Dfile.encoding=UTF-8",
                "-Dstdout.encoding=UTF-8", "-Dstderr.encoding=UTF-8",
                "-Dsun.stdout.encoding=UTF-8", "-Dsun.stderr.encoding=UTF-8",
                "-cp", dossier.toString(), "Main")
                .directory(dossier.toFile())
                .redirectErrorStream(true)
                .redirectInput(entreeVide.toFile())
                .redirectOutput(sortie.toFile())
                .start();
        try {
            if (!processus.waitFor(delaiMaxSecondes, TimeUnit.SECONDS)) {
                return new ResultatExecution(Etat.TEMPS_DEPASSE,
                        "Programme arrêté après " + delaiMaxSecondes + " secondes. Boucle infinie ?");
            }
            Etat etat = processus.exitValue() == 0 ? Etat.REUSSI : Etat.ERREUR_EXECUTION;
            return new ResultatExecution(etat, lireDebut(sortie));
        } finally {
            processus.destroyForcibly().waitFor();
        }
    }

    private static String lireDebut(Path fichier) throws IOException {
        try (InputStream flux = Files.newInputStream(fichier)) {
            return new String(flux.readNBytes(TAILLE_MAX_SORTIE), StandardCharsets.UTF_8);
        }
    }

    private static void supprimer(Path dossier) {
        File[] fichiers = dossier.toFile().listFiles();
        if (fichiers != null) {
            for (File fichier : fichiers) {
                fichier.delete();
            }
        }
        dossier.toFile().delete();
    }
}
