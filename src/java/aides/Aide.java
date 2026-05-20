package aides;

import aides.view.AideView;
import cases.Case;
import cases.CasePiece;
import niveau.Etage;
import niveau.Level;
import niveau.LevelPlacementListener;
import pieces.Piece;
import plateau.PlacementListener;
import plateau.Plateau;
import utilitaire.Coordonnees;
import utilitaire.Minuteur;
import utilitaire.Mouvement;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Un système pouvant donner des indices aux joueurs
 */
public class Aide implements LevelPlacementListener, Runnable, Minuteur.MinuteurListener {
    private static final String lienImage = "case_aide.png";

    private final Level level;
    private RechercheSolution rechercheSolution;
    private List<RechercheSolution.Etat> sol;
    private int ind = 0;
    private final AideView aideView;
    private Minuteur chronometre;
    private boolean estFragmente;

    private int nbAides = 5;
    private int aidesUtilises = 0;
    private Coordonnees placementAide;
    private Plateau plPlacementAide;

    /**
     * Le nombre maximum d'aides maximum
    */
    public static final int MAX_AIDES = 5;
    public static final int TEMPS_ENTRE_AJOUT_AIDES = 100; // en secondes

    /**
     * Crée une nouvelle instance d'aide, et ajoute des écouteurs au plateau donné
     * @param l Le niveau pour lequel donner des indices
     * @see PlacementListener
     * @see RechercheSolution
     */
    public Aide(Level l) {
        this.level = l;
        this.aideView = new AideView(this);
        level.addListener(this);
        recalcule();
    }

    /**
     * Permet d'utiliser une aide
     * @param aide Le type d'aide à utiliser
     * @return Le résultat de l'aide, ou {@code null} si aucune n'aide est disponible
     * @see TypeAide
     * @see ResultatAide
     */
    public ResultatAide utiliserAide(TypeAide aide) {
        if (nbAides == 0) return null;

        ResultatAide res = switch (aide) {
            case EST_POSSIBLE -> new ResultatAide(isSolvable());
            case PROCHAINE_PIECE -> new ResultatAide(getNextPiece());
            case PROCHAINE_ROTATION -> new ResultatAide(getNextRotation());
            case COORDONNES -> new ResultatAide(getNextPlacement());
        };
        nbAides--;
        aidesUtilises++;
        startChronoAides();
        return res;
    }

    /**
     * Savoir si le niveau peut être résolu à partir de la solution actuelle
     * @return {@code true} si le niveau peut être résolu, {@code false} sinon
     */
    public boolean isSolvable() {
        return sol != null;
    }

    /**
     * Retourne la prochaine pîèce à placer, ou {@code null} si le niveau ne peut pas être résolu.
     * @return la prochaine pîèce à placer, ou {@code null} si le niveau ne peut pas être résolu.
     * @see Piece
     */
    public Piece getNextPiece() {
        if (sol == null || ind >= sol.size()) return null;
        return sol.get(ind).piece;
    }

    /**
     * Retourne où placer la prochaine piece, ou {@code null} si le niveau ne peut pas être résolu.
     * @return les coordonnées de la prochaine pièce à placer, ou {@code null} si le niveau ne peut pas être résolu.
     * @see Coordonnees
     */
    public Coordonnees getNextPlacement() {
        if (sol == null || ind >= sol.size()) return null;

        RechercheSolution.Etat etat = sol.get(ind);
        plPlacementAide = level.getEtage(etat.etage).getPlateau();
        placementAide = etat.coords;

        level.getEtage(etat.etage).getPlateau().setCase(etat.coords, new Case(true, false, false, lienImage));
        level.getEtage(etat.etage).getPlateau().getPlateauView().update();

        return etat.coords;
    }

    /**
     * Retourne la rotation de la prochaine pièce à placer, ou {@code null} si le niveau ne peut pas être résolu.
     * @return la rotation de la prochaine pièce à placer, ou {@code null} si le niveau ne peut pas être résolu.
     * @see Piece
     */
    public int getNextRotation() {
        if (sol == null || ind >= sol.size()) return -1;
        return sol.get(ind).rotation;
    }

    /**
     * Savoir si le chemin est fragmenté
     * @return {@code true} si le chemin est fragmenté, {@code false} sinon
     */
    private boolean estFragemente() {
        Map<Integer, List<Coordonnees>> casesVues = level.getCasesVu();
        HashMap<Integer, Plateau> etages = new HashMap<>();

        for (Map.Entry<Integer, Etage> entry : level.getEtages().entrySet()) {
            Integer i = entry.getKey();
            Etage etage = entry.getValue();

            etages.put(i, etage.getPlateau().getCopieCases());
        }

        for (Map.Entry<Integer, List<Coordonnees>> entry : casesVues.entrySet()) {
            Integer i = entry.getKey();
            List<Coordonnees> cases = entry.getValue();

            Plateau p = etages.get(i);
            for (Coordonnees c : cases) {
                p.setCase(c, Case.instance);
            }

            for (Case[] row : p.getCases()) {
                for (Case c : row) {
                    if (c instanceof CasePiece) {
                        estFragmente = true;
                        return true;
                    }
                }
            }
        }

        estFragmente = false;
        return false;
    }

    /**
     * Savoir si le chemin est fragmenté via la dernière valeur calculée
     * @return {@code true} si le chemin est fragmenté, {@code false} sinon
     */
    public boolean getEstFragemente() { return estFragmente; }

    /* ---------------------
     *  Placement Listeners
     * --------------------- */

    @Override
    public void onPlace(int etage, Piece p, Mouvement[] piece, Coordonnees coords) {
        retireAidePlacement();

        // Si pas de solution, ou le chemin est fragmenté, on recalcule
        if (estFragemente() || sol == null || !rechercheSolution.isOver()) {
            recalcule();
            return;
        }
        // Sinon, on regarde le prochain état du plateau dans la solution trouvée
        // Si elle égale, on avance, sinon on recalcule et réinitalise ind
        try {
            RechercheSolution.Etat lastSol = sol.get(ind);
            if (!lastSol.equals(etage, piece, coords)) {
                recalcule();
            } else {
                ind++;
            }
        } catch (IndexOutOfBoundsException e) {
            recalcule();
        }

    }

    @Override
    public void onRemove(int etage, Piece p, Mouvement[] piece, Coordonnees coords) {
        retireAidePlacement();

        // Si pas de solution, on recalcule
        if (estFragemente() || sol == null || !rechercheSolution.isOver()) {
            recalcule();
            return;
        }

        // Sinon, on regarde la solution actuelle et si la même pièce a été retirée, on recule
        // sinon on recalcule
        try {
            RechercheSolution.Etat lastSol = sol.get(ind - 1);
            if (!lastSol.equals(etage, piece, coords)) {
                recalcule();
            } else {
                ind--;
            }

        } catch (IndexOutOfBoundsException e) {
            recalcule();
        }
    }

    /**
     * Retire l'ancien marqueur d'aide
     */
    private void retireAidePlacement() {
        if (placementAide == null) return;
        if (!plPlacementAide.getCase(placementAide).getImage().equals(lienImage)) return;

        plPlacementAide.setCase(placementAide, Case.instance);
        plPlacementAide = null;
        placementAide = null;
    }

    /* -----------------------------
     *  Listeners RechercheSolution
     * ----------------------------- */

    /**
     * Appelé lorsque la RechercheSolution est terminée
     */
    @Override
    public void run() {
        sol = rechercheSolution.getFirstSol();
        aideView.refresh();
    }

    /**
     * Recalcule une solution avec le plateau actuel
     */
    private void recalcule() {
        if (rechercheSolution != null) {
            rechercheSolution.removeListener(this);
            rechercheSolution.stop();
        }

        sol = null;
        if (estFragmente) return;

        rechercheSolution = new RechercheSolution(level);
        rechercheSolution.addListener(this);
        ind = 0;
    }

    /* -------------------
     *  MinuteurListeners
     * ------------------- */

    private void startChronoAides() {
        if (nbAides == MAX_AIDES) return;
        if (chronometre != null) return;
        chronometre = new Minuteur(TEMPS_ENTRE_AJOUT_AIDES, this);
        chronometre.start();
    }

    @Override
    public void onEnd() {
        chronometre = null;
        nbAides = Math.min(MAX_AIDES, nbAides + 1);
        if (nbAides != MAX_AIDES) {
            startChronoAides();
        }
        aideView.refresh();
    }

    @Override
    public void onTick(int secondesLeft) {
        if (secondesLeft == TEMPS_ENTRE_AJOUT_AIDES) return;
        aideView.refresh();
    }

    public int getSecondesLeft() {
        if (chronometre == null) return -1;
        return chronometre.getSecondesLeft();
    }

    /**
     * Retire tous les écouteurs associés à cette instance d'Aide
     */
    public void unregister() {
        if (rechercheSolution != null) {
            rechercheSolution.removeListener(this);
            rechercheSolution.stop();
        }
        if (chronometre != null) chronometre.forceStop();
        chronometre = null;
        level.removeListener(this);
    }
    
    /**
     * Retourne le nombre d'aides données
     * @return le nombre d'aides données
     */
    public int getNbAides() {
        return nbAides;
    }

    public int getAidesUtilises() { return aidesUtilises; }

    public AideView getView() { return aideView; }
    public boolean isReady() { return !estFragmente && rechercheSolution != null && rechercheSolution.isOver(); }

    /**
     * Le résultat d'une aide
     */
    public static class ResultatAide {
        public final boolean isSolvable;
        public final Piece nextPiece;
        public final int nextRotation;
        public final Coordonnees nextPlacement;

        /**
         * Crée un résultat aide pour "Est-il solvable"
         * @param isSolvable {@code true} si le niveau peut être résolu, {@code false} sinon
         */
        public ResultatAide(boolean isSolvable) {
            this.isSolvable = isSolvable;
            nextPiece = null;
            nextRotation = -1;
            nextPlacement = null;
        }

        /**
         * Crée un résultat aide pour "Prochaine pièce à placer"
         * @param nextPiece La prochaine pièce à placer, ou {@code null} si le niveau ne peut pas être résolu
         */
        public ResultatAide(Piece nextPiece) {
            this.nextPiece = nextPiece;
            isSolvable = nextPiece != null;
            nextRotation = -1;
            nextPlacement = null;
        }

        /**
         * Crée un résultat aide pour "Rotation de la prochaine pièce à placer"
         * @param nextRotation La rotation de la prochaine pièce à placer ou {@code -1} si le niveau ne peut pas être résolu
         */
        public ResultatAide(int nextRotation) {
            this.nextRotation = nextRotation;
            isSolvable = nextRotation != -1;
            nextPiece = null;
            nextPlacement = null;
        }

        /**
         * Crée un résultat aide pour "Placement de la prochaine pièce à placer"
         * @param nextPlacement Le placement de la prochaine pièce à placer ou {@code null} si le niveau ne peut pas être résolu
         */
        public ResultatAide(Coordonnees nextPlacement) {
            this.nextPlacement = nextPlacement;
            isSolvable = nextPlacement != null;
            nextRotation = -1;
            nextPiece = null;
        }
    }
}
