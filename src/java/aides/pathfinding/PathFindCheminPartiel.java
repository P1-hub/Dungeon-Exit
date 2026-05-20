package aides.pathfinding;

import cases.Case;
import cases.CasePiece;
import cases.Objectif;
import plateau.Plateau;
import utilitaire.Coordonnees;
import utilitaire.Mouvement;

import java.util.List;

public class PathFindCheminPartiel extends PathFinding {
    private final List<Coordonnees> seen;

    public PathFindCheminPartiel(Coordonnees start, Coordonnees end, Plateau plateau, List<Coordonnees> seen) {
        super(start, end, plateau, false);
        this.seen = seen;

        super.step();
    }

    @Override
    protected boolean isValidNext(Coordonnees next, Mouvement m) {
        try {
            if (visited.contains(next)) return false; // Déjà visité
            if (seen.contains(next)) return true;
            if (next.equals(endCoords)) return true;

            Case nextCase = plateau.getCase(next);
            return nextCase instanceof CasePiece || nextCase instanceof Objectif; // Pas de chemin
        } catch (IllegalArgumentException ignored) {
            return false;
        }
    }
}
