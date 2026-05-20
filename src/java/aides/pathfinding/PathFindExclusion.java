package aides.pathfinding;

import plateau.Plateau;
import utilitaire.Coordonnees;
import utilitaire.Mouvement;

import java.util.List;

public class PathFindExclusion extends PathFinding {
    private final List<Coordonnees> seen;

    public PathFindExclusion(Coordonnees start, Coordonnees end, Plateau plateau, List<Coordonnees> seen) {
        super(start, end, plateau, false);
        this.seen = seen;

        super.step();
    }

    @Override
    protected boolean isValidNext(Coordonnees next, Mouvement m) {
        if (seen.contains(next) && !plateau.estPont(next)) return false;
        return super.isValidNext(next, m);
    }
}