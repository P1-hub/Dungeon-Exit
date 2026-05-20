package aides.pathfinding;

import cases.Case;
import cases.CasePiece;
import cases.CasePont;
import cases.Objectif;
import plateau.Plateau;
import utilitaire.Coordonnees;
import utilitaire.Mouvement;

import java.util.ArrayList;
import java.util.List;

/**
 * Une classe qui permet de trouver un chemin entre deux points avec du backtracking
 */
public class PathFinding {
    protected Coordonnees coords;
    protected final Coordonnees endCoords;
    private final List<Mouvement> sol = new ArrayList<>();
    private List<Mouvement> firstSol;
    private List<Coordonnees> firstVisited;
    protected final List<Coordonnees> visited = new ArrayList<>();
    protected final Plateau plateau;
    private Coordonnees caseFinale;

    /**
     * Crée une nouvelle instance de PathFinding
     * @param start Les coordonnées de départ
     * @param end Les coordonnées de fin
     * @param plateau Le plateau sur lequel les déplacements seront fait
     */
    public PathFinding(Coordonnees start, Coordonnees end, Plateau plateau) {
        this(start, end, plateau, true);
    }

    /**
     * @param start Les coordonnées de départ
     * @param end Les coordonnées de fin
     * @param plateau Le plateau sur lequel les déplacements seront fait
     * @param startPathFinding {@code true} si le backtracking doit être démarré immédiatement, {@code false} sinon
     * @throws IllegalArgumentException si plateau est null, ou start / fin sont en dehors du plateau donné
     */
    protected PathFinding(Coordonnees start, Coordonnees end, Plateau plateau, boolean startPathFinding) {
        if (plateau == null) throw new IllegalArgumentException("plateau ne peut pas être null!");
        if (!plateau.isWithinBounds(start)) throw new IllegalArgumentException("Les coordonnées de départ sont en dehors du plateau!");
        if (!plateau.isWithinBounds(end)) throw new IllegalArgumentException("Les coordonnées de fin sont en dehors du plateau!");

        this.coords = start;
        this.endCoords = end;
        this.plateau = plateau;
        caseFinale = start;

        firstVisited = List.of(start);
        if (startPathFinding) step();
    }

    /**
     * Effectue une étape du backtracking
     */
    protected void step() {
        if (firstSol != null) return;

        if (!isSol()) {
            for (Mouvement m : possibleNext()) {
                coords = m.apply(coords);
                sol.add(m);
                visited.add(coords);

                step();

                sol.removeLast();
                visited.removeLast();
                coords = m.reverse(coords);
            }
        } else {
            firstSol = List.copyOf(sol);
            firstVisited = List.copyOf(visited);
        }
    }

    /**
     * Retourne la première solution trouvée
     * @return La première solution
     */
    public List<Mouvement> getFirstSol() { return firstSol; }

    /**
     * Savoir si un chemin existe entre les deux points donnés
     * @return {@code true} si un chemin existe, {@code false} sinon
     */
    public boolean existeChemin() { return firstSol != null; }

    /**
     * Retourne la liste des cases visitées si un chemin existe
     * @return La Liste des cases visitées, ou {@code null} s'il n'existe pas de chemin
     */
    public List<Coordonnees> getVisited() { return firstVisited; }

    /**
     * Retourne la case à la fin du chemin
     * @return la case à la fin du chemin
     */
    public Coordonnees getCaseFinale() { return caseFinale; }

    /**
     * Retourne true si le mouvement actuel est une solution
     * @return true si les coordonnées actuelles sont égales aux coordonnées de fin, false sinon
     */
    private boolean isSol() { return endCoords.equals(coords); }

    /**
     * Retourne la liste des mouvements possibles
     * C'est-à-dire les mouvements qui vont vers une case non bloquée, et n'ayant pas déjà été visitée
     * @return La liste des mouvements possibles triés par leur distance au point d'arrivée
     */
    private List<Mouvement> possibleNext() {
        List<Mouvement> possible = new ArrayList<>();
        for (Mouvement m : Mouvement.values()) {
            Coordonnees next = m.apply(coords);
            if (!isValidNext(next, m)) continue;

            possible.add(m);

            long casesAdj = plateau.getCasesAdjacentes(next).stream().filter(Case::bloquePlacement).count();
            if (casesAdj <= 1) {
                caseFinale = next;
                firstVisited = new ArrayList<>(visited);
                firstVisited.add(next);
            }
        }

        return possible;
    }

    /**
     * Savoir si les coordonnées fournies peuvent faire parti du chemin
     * @param next Les coordonnées à vérifier
     * @return {@code true} si la coordonnée peut faire partie de la solution, {@code false} sinon
     */
    protected boolean isValidNext(Coordonnees next, Mouvement m) {
        try {
            Case courrant = plateau.getCase(coords);

            if (courrant instanceof CasePont) {
                // Si on la case où on est est un pont, alors le mouvement qu'on fait doit être le même que celui d'avant
                return m == sol.getLast();

            }
            Case nextCase = plateau.getCase(next);

            if (visited(next)) return false; // Déjà visité

            if (!(nextCase instanceof CasePiece) && !(nextCase instanceof Objectif)) return false; // Pas de chemin

            return (!(nextCase instanceof Objectif) || next.equals(endCoords)); // Si case obj de fin est la fin
        } catch (IllegalArgumentException ignored) {
            return false;
        }
    }

    /**
     * Savoir si la case a déjà été visitée
     * @param c Les coordonnées à vérifier
     * @return {@code true} si la case à déjà été visitée, {@code false} sinon
     */
    private boolean visited(Coordonnees c) {
        for (Coordonnees n : visited) {
            if (n.equals(c)) return true;
        }

        return false;
    }
}
