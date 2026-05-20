package utilitaire;

import aides.pathfinding.PathFinding;
import cases.ObjectifType;
import plateau.Plateau;

import javax.swing.*;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class Utilitaires {
    private static final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
    public static final List<Coordonnees> changementsDiagonal = List.of(new Coordonnees(1, 1), new Coordonnees(1, -1), new Coordonnees(-1, 1), new Coordonnees(-1, -1));
    public static final List<Mouvement> mouvementsCardinaux = List.of(Mouvement.BAS, Mouvement.HAUT, Mouvement.GAUCHE, Mouvement.DROITE);

    /**
     * Exécute une fonction après un certain délai
     * @param delay Le délai après lequel l'éxécuter, en millisecondes
     * @param f La fonction à exécuter
     */
    public static void runLater(int delay, Runnable f) {
        Timer timer = new Timer(delay, e -> f.run());
        timer.setRepeats(false);
        timer.start();
    }

    /**
     * Exécute une méthode périodiquement
     * @param delai Délai initial avant la première exécution (en millisecondes)
     * @param period Fréquence d'exécution (en millisecondes)
     * @param tache La méthode à exécuter
     */
    public static void runPeriodically(long delai, long period, Runnable tache) {
        scheduler.scheduleAtFixedRate(tache, delai, period, TimeUnit.MILLISECONDS);
    }

    /**
     * Savoir si les deux pièces sont les mêmes
     * @param p1 Pièce à comparer
     * @param p2 Pièce à comparer
     * @return {@code true} si les deux pièces sont les mêmes, {@code false} sinon
     */
    public static boolean memePiece(Mouvement[] p1, Mouvement[] p2) {
        if (p1.length == 0 && p2.length == 0) return true;
        return Arrays.equals(p1, 0, p1.length - 1, p2, 0, p2.length - 1);
    }

    /**
     * Savoir si un chemin existe entre 2 coordonnées dans un plateau
     * @param p Le plateau sur lequel vérifier le chemin
     * @param start Les coordonnées de départ
     * @param fin Les coordonnées de fin
     * @return {@code true} si un chemin existe, {@code false} sinon
     * @throws IllegalArgumentException si plateau est null, ou start / fin sont en dehors du plateau donné
     */
    public static boolean existeChemin(Plateau p, Coordonnees start, Coordonnees fin) {
        return (new PathFinding(start, fin, p)).getFirstSol() != null;
    }

    /**
     * Savoir si un chemin existe entre des coordonnées données, et un objectif
     * @param p Le plateau sur lequel vérifier le chemin
     * @param start Les coordonnées de départ
     * @param obj L'objectif à atteindre
     * @return {@code true} si un chemin existe, {@code false} sinon
     * @throws IllegalArgumentException si plateau est null, ou start sont en dehors du plateau donné
     */
    public static boolean existeChemin(Plateau p, Coordonnees start, ObjectifType obj) {
        Coordonnees coordsObj = p.getLocation(obj);
        if (coordsObj == null) return false;
        return existeChemin(p, start, coordsObj);
    }

    /**
     * Formate un certain nombre de secondes sous forme m:s
     * @param secondes Le nombre de secondes
     * @return Le temps sous forme m:s
     */
    public static String formatMinSec(int secondes) {
        int mins = secondes / 60;
        int secs = secondes % 60;
        return mins + ":" + ((secs < 10) ? "0" : "") + secs;
    }
}
