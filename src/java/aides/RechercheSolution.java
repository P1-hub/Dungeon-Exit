package aides;

import aides.pathfinding.PathFindExclusion;
import cases.Case;
import cases.Objectif;
import cases.ObjectifType;
import niveau.Etage;
import niveau.InvalidLevelException;
import niveau.Level;
import pieces.Piece;
import plateau.Plateau;
import utilitaire.*;

import java.util.*;

/**
 * Permet de rechercher des solutions aux niveaux
 */
public class RechercheSolution {
    private static final List<Rotation> rotations = List.of(Rotation.NONE, Rotation.HORIZONTAL, Rotation.VERTICAL, Rotation.INVERSE);

    private final Level level;
    private Plateau plateau;
    private final List<Etat> sol = new ArrayList<>();
    private Coordonnees curr;
    private final List<Cible> listDistances = new ArrayList<>();
    private int etageActuel, indTarget;

    // Indique si la recherche est terminée
    private boolean isOver = false;
    private List<Etat> firstSol;
    private final List<Runnable> endListeners = new ArrayList<>();

    // Données du niveau
    private final HashMap<Integer, Coordonnees> locationEscalier;
    private final HashMap<Integer, Plateau> etages = new HashMap<>();
    private final HashMap<Piece, Integer> restantes;
    private int piecesLimites;
    private final Thread instance;

    /**
     * Crée une nouvelle instance de RechercheSolution
     * @param niv Le niveau pour lequel rechercher une solution
     */
    public RechercheSolution(Level niv) {
        level = niv;

        locationEscalier = level.getLocationEscaliers();
        piecesLimites = level.getLimitePieces();
        restantes = new HashMap<>(level.getNbrPieces());

        for (Map.Entry<Integer, Etage> entry : niv.getEtages().entrySet()) {
            Integer i = entry.getKey();
            Etage etage = entry.getValue();

            etages.put(i, etage.getPlateau().getCopieCases());
        }

        getListTargets();

        Pair<Integer, Coordonnees> progress = getCaseLaPlusLoin();
        indTarget = progress.getFirst();
        curr = progress.getSecond();
        plateau = etages.get(etageActuel);

        sol.add(new Etat(null, curr, 0, null, -1, curr, listDistances.get(indTarget).etage));

        instance = new Thread(() -> {
            step();
            isOver = true;
            endListeners.forEach(Runnable::run);
        });

        instance.start();
    }

    /**
     * Remplis la liste des objectifs à atteindre successivement, et leur distance comparée à l'ancienne cible
     * @see Cible
     */
    private void getListTargets() {
        HashMap<Integer, Coordonnees> locEscalier = level.getLocationEscaliers();
        Pair<Integer, Coordonnees> curr = level.getLocation(ObjectifType.values()[0]);
        if (curr == null) throw new InvalidLevelException("Le niveau ne contient pas de case porte");
        listDistances.add(new Cible(curr.getFirst(), ObjectifType.values()[0], 0));
        for (ObjectifType obj : ObjectifType.values()) {
            if (obj == ObjectifType.values()[0]) continue;
            if (obj == ObjectifType.ESCALIER) break;

            Pair<Integer, Coordonnees> next = level.getLocation(obj);
            if (next == null) throw new InvalidLevelException("Le niveau ne contient pas pas de case " + obj);

            // Si ils ne sont pas sur le même plateau, alors deux trajets
            if (!Objects.equals(curr.getFirst(), next.getFirst())) {
                // Trajet: Objectif actuel -> Escalier
                Coordonnees escalierStart = locEscalier.get(curr.getFirst());
                if (escalierStart == null) throw new InvalidLevelException("Le niveau contient des objectifs sur différent plateaux, mais il n'y pas d'escalier au niveau " + curr.getFirst());
                listDistances.add(new Cible(curr.getFirst(), ObjectifType.ESCALIER, curr.getSecond().getDistanceCases(escalierStart) - 1));

                // Trajet: Escalier -> Objectif prochain
                Coordonnees escalierFin = locEscalier.get(next.getFirst());
                if (escalierFin == null) throw new InvalidLevelException("Le niveau contient des objectifs sur différent plateaux, mais il n'y pas d'escalier au niveau " + next.getFirst());
                listDistances.add(new Cible(next.getFirst(), obj, next.getSecond().getDistanceCases(escalierFin) - 1));
            } else {
                // Sinon un seul
                listDistances.add(new Cible(next.getFirst(), obj, curr.getSecond().getDistanceCases(next.getSecond()) - 1));
            }
            curr = next;
        }

        listDistances.add(new Cible(-1, null, 0));
    }

    /**
     * Retourne le dernier objectif atteint, et les coordonnées de la case la plus proche du prochain objectif
     * @return le dernier objectif atteint, et les coordonnées de la case la plus proche du prochain objectif
     */
    private Pair<Integer, Coordonnees> getCaseLaPlusLoin() {
        Pair<Integer, Coordonnees> loc = level.getLocation(ObjectifType.values()[0]);
        if (loc == null) throw new InvalidLevelException("Le plateau n'a pas de case départ");
        Coordonnees prev = loc.getSecond();
        int etage = loc.getFirst();
        HashMap<Integer, List<Coordonnees>> lastSeen = new HashMap<>();
        for (int i = 1; i < listDistances.size() - 1; i++) {
            Plateau pl = etages.get(etage);
            Cible current = listDistances.get(i);
            Coordonnees next = pl.getLocation(current.objectif);
            if (next == null) throw new IllegalStateException("La case contenant " + current.objectif + " à disparu?");

            PathFindExclusion chemin = new PathFindExclusion(prev, next, pl, lastSeen.getOrDefault(etage, List.of()));
            if (!chemin.existeChemin()) {
                etageActuel = etage;
                return new Pair<>(i, chemin.getCaseFinale());
            }

            lastSeen.put(etage, chemin.getVisited());
            etage = current.objectif == ObjectifType.ESCALIER ? listDistances.get(i + 1).etage : etage;
            prev = current.objectif == ObjectifType.ESCALIER ? locationEscalier.get(etage) : next;
        }

        etageActuel = etage;

        return new Pair<>(listDistances.size() - 2, prev);
    }

    /**
     * Effectue une étape du backtracking
     */
    private void step() {
        if (firstSol != null) return;

        if (!isSol()) {
            if (Thread.currentThread().isInterrupted()) return;
            if (impossible()) return;

            for (Etat e : getPossibles()) {
                if (firstSol != null) return;

                sol.add(e);
                curr = e.prochainesCoords;
                if (e.piece.estPont()) plateau.placerPiecePont(e.piece, e.mouvements, e.coords, false);
                    else plateau.placerPiece(e.piece, e.mouvements, e.coords, false);
                utiliserPiece(e.piece);
                indTarget = e.indiceCible;
                etageActuel = e.etage;
                plateau = etages.get(etageActuel);

                step();

                sol.removeLast();
                etageActuel = sol.getLast().etage;
                plateau = etages.get(etageActuel);
                plateau.retirerPiece(e.piece, e.mouvements, e.coords, false);
                recupererPiece(e.piece);
                indTarget = sol.getLast().indiceCible;
                curr = sol.getLast().prochainesCoords;
            }

        } else {
            firstSol = List.copyOf(sol.subList(1, sol.size()));
        }
    }

    public void utiliserPiece(Piece piece) {
        if (piecesLimites >= 0) piecesLimites = Math.max(0, piecesLimites - 1);
        restantes.put(piece, restantes.getOrDefault(piece, 0) - 1);
    }

    public void recupererPiece(Piece piece) {
        if (piecesLimites >= 0) piecesLimites++;
        restantes.put(piece, restantes.getOrDefault(piece, 0) + 1);
    }

    private boolean isSol() {
        return listDistances.get(indTarget).objectif == null;
    }
    
    /**
     * Retourne distance jusqu'au prochain objectif
     * @return Distance entre les coordonnées données et l'objectif
     */
    private double getDistanceToNext(Coordonnees c) {
        Coordonnees loc = plateau.getLocation(listDistances.get(indTarget).objectif);
        if (loc == null) return Double.MAX_VALUE;
        return c.getDistance(loc);
    }

    /**
     * Retourne le nombre de cases jusqu'au prochain objectif
     * @return Nombre de cases entre les coordonnées données et l'objectif
     */
    private int getDistanceToNextCases(Coordonnees c) {
        Coordonnees loc = plateau.getLocation(listDistances.get(indTarget).objectif);
        if (loc == null) return Integer.MAX_VALUE;
        return c.getDistanceCases(loc);
    }

    /**
     * Retourne la liste des pièces qui peuvent être utilisés
     * @return La liste des pièces utilisables
     */
    private List<Piece> getPiecesDispo() {
        if (piecesLimites == 0) return new ArrayList<>();
        return restantes.keySet().stream().filter(p -> restantes.getOrDefault(p, 0) > 0).toList();
    }

    /**
     * Retourne la liste des prochaines positions possibles
     * @return La liste des prochaines positions possibles
     */
    private List<Etat> getPossibles() {
        List<Etat> possibles = new ArrayList<>();

        // Pour toutes les cases autour de la dernière case visitée...
        for (Mouvement m : Mouvement.values()) {
            Coordonnees next = m.apply(curr);

            // Si elle n'est pas vide ou en dehors, on passe
            if (!plateau.isWithinBounds(next) || !plateau.getCase(next).canPlaceOn()) continue;

            // On regarde pour chaque pièce
            for (Piece p : getPiecesDispo()) {
                ArrayList<Mouvement[]> symetries = new ArrayList<>();

                // et pour chaque rotation
                for (Rotation r : rotations) {
                    Mouvement[] symetrie = r.apply(p.mouvements);

                    for (int i = 0; i < 4; i++) {
                        Mouvement[] rot = Rotation.ROTATION_90.applyN(symetrie, i);

                        // Si on a déjà fait cette pièce, on passe
                        if (contientPiece(symetries, rot)) continue;
                        symetries.add(rot);

                        // Si on ne peut pas la placer, on passe
                        if (p.estPont()) {
                            if (!plateau.peutPoserPont(rot, next)) continue;
                            if (rot[1].apply(next).equals(curr)) continue;
                        } else {
                            if (!plateau.peutEtrePlace(rot, next)) continue;
                        }

                        boolean valide = true;
                        int indSuivant = indTarget;
                        Cible cible = listDistances.get(indTarget);
                        Coordonnees caseSuivante = getCaseSuivante(next, rot);
                        int etage = etageActuel;

                        // Sinon, on regarde les cases autour
                        for (Case c : plateau.getCasesAdjacentes(caseSuivante)) {
                            // Si ce n'est pas une case objectif, rien à vérif
                            if (!(c instanceof Objectif obj)) continue;

                            ObjectifType objCase = obj.getObjectifsType();
                            Cible prev = listDistances.get(indTarget - 1);
                            if (objCase == prev.objectif) continue;

                            // Sinon, si c'est pas le prochain dans la liste, on
                            // dit que c'est invalide, et on passe le reste
                            if (objCase != cible.objectif) {
                                valide = false;
                                break;
                            }

                            indSuivant = indTarget + 1;

                            if (objCase == ObjectifType.ESCALIER) {
                                etage = listDistances.get(indTarget + 1).etage;
                                caseSuivante = locationEscalier.get(etage);
                                if (caseSuivante == null) throw new InvalidLevelException("Le niveau contient des objectifs sur différent plateaux, mais il n'y pas d'escalier au niveau " + etage);
                            } else {
                                caseSuivante = plateau.getLocation(obj.getObjectifsType());
                            }
                        }
                        if (!valide) continue;

                        Etat e = new Etat(p, next, indSuivant, rot, i, caseSuivante, etage);
                        possibles.add(e);
                    }
                }
            }
        }

        possibles.sort((e1, e2) -> e2.score - e1.score);

        return possibles;
    }

    /**
     * Permet de noter un état
     * @param e L'état à noter
     * @return Un entier représentant le score de l'état
     */
    private int getScoreEtat(Etat e) {
        if (e.cible.objectif == null) return 1;
        if (e.indiceCible != indTarget) return 0;

        int score = (int) (-Math.round(getDistanceToNext(e.prochainesCoords) * 10000));

        if (e.piece.estPont()) score = (int) ((double) score * 1.05);

        return score;
    }

    /**
     * Savoir si une liste contient une pièce donnée
     * @param list La liste dans laquelle regarder
     * @param piece La pièce à rechercher
     * @return {@code true} si la liste contient déjà la pièce, {@code false} sinon
     */
    private boolean contientPiece(List<Mouvement[]> list, Mouvement[] piece) {
        for (Mouvement[] m : list) {
            if (Utilitaires.memePiece(m, piece)) return true;
        }
        return false;
    }

    /**
     * Permet d'obtenir la case suivante après placement de la pièce
     * @param coords Les coordonnées de départ
     * @param m Les mouvements à suivre
     * @return Les coordonnées après applications des mouvements de la pièce
     */
    private Coordonnees getCaseSuivante(Coordonnees coords, Mouvement[] m) {
        for (int i = 0; i < m.length - 1; i++) {
            coords = coords.apply(m[i]);
        }
        return coords;
    }

    public List<Etat> getFirstSol() { return firstSol; }
    public boolean isOver() { return isOver; }

    /*
     -----------------------
     Conditions impossibles
     -----------------------
     */

    /**
     * Savoir si un niveau est impossible à résoudre à partir d'une position
     * @return {@code true} si le niveau est impossible, {@code false} sinon
     */
    private boolean impossible() {
        if (getPiecesDispo().isEmpty()) return true;
        if (level.getLimitePieces() == 0) return true;

        return predDistanceTotale() || predCoinsObjectifs();
    }

    /**
     * Savoir si la distance que l'on peut parcourir n'est pas suffisante pour terminer le niveau
     * @return {@code false} si la distance est suffisante, {@code true} sinon.
     */
    private boolean predDistanceTotale() {
        int distanceTotale = 0;
        for (int i = indTarget + 1; i < listDistances.size() - 1; i++) {
            distanceTotale += listDistances.get(i).distancePrecedent;
        }

        int sumX = 0, sumY = 0;
        for (Map.Entry<Piece, Integer> entry : level.getNbrPieces().entrySet()) {
            Piece p = entry.getKey();
            Integer qte = entry.getValue();
            if (qte == 0) continue;

            Coordonnees changement = p.getChangementCoords();
            sumX += Math.abs(changement.getX()) * qte;
            sumY += Math.abs(changement.getY()) * qte;
        }


        int distanceToNext = getDistanceToNextCases(curr);
        if (distanceToNext == Integer.MAX_VALUE) return true;
        return sumX + sumY < (distanceTotale + distanceToNext - 1);
    }

    /**
     * Savoir si tous les objectifs ne peuvent pas être traversés
     * @return {@code false} si tous les objectifs peuvent être traversés, {@code true} sinon.
     */
    private boolean predCoinsObjectifs() {
        int reqEscalier = (int) listDistances.stream().filter(c -> c.objectif == ObjectifType.ESCALIER).count();

        for (int i = indTarget; i < listDistances.size() - 1; i++) {
            Cible curr = listDistances.get(i);

            Plateau p = etages.get(curr.etage);
            Coordonnees loc = p.getLocation(curr.objectif);
            // Vérifications adjacences sur la case actuelle
            if (loc == null) continue;

            int casesLibres = getNbAccessibles(p, loc);

            int req;
            if (curr.objectif == ObjectifType.ESCALIER) req = reqEscalier;
            else if (curr.objectif == ObjectifType.SORTIE) req = 1;
            else req = 2;

            if (casesLibres < req) return true;
        }

        return false;
    }

    /**
     * Permet d'obtenir le nombre de cases accessibles autour de la case actuelle
     * @param p Le plateau sur lequel tester
     * @param c Les coordonnées à tester
     * @return Le nombre de cases accessibles autour de la case actuelle
     */
    private int getNbAccessibles(Plateau p, Coordonnees c) {
        if (!p.isWithinBounds(c)) return 0;

        int casesLibres = 0;
        for (Mouvement m : Mouvement.values()) {
            Coordonnees coords = m.apply(c);
            if (!p.isWithinBounds(c)) continue;

            Coordonnees c1 = (Rotation.ROTATION_90.apply(m)).apply(coords);
            Coordonnees c2 = (Rotation.ROTATION_INVERSE_90.apply(m)).apply(coords);

            if (!p.isWithinBounds(c1) && !p.isWithinBounds(c2)) continue;

            boolean bloqueB1 = p.isWithinBounds(c1) && p.getCase(c1).bloquePlacement();
            boolean bloqueB2 = p.isWithinBounds(c2) && p.getCase(c2).bloquePlacement();

            if (!bloqueB1 && !bloqueB2) casesLibres++;
        }
        return casesLibres;
    }

    /**
     * Arrête l'instance de RechercheSolution
     */
    public void stop() { if (instance != null) instance.interrupt(); }

    /**
     * Ajoute un écouteur qui sera appelé lorsque la recherche est terminée
     * @param listener L'écouteur
     */
    public void addListener(Runnable listener) { endListeners.add(listener); }

    /**
     * Retire un écouteur qui sera appelé lorsque la recherche est terminée
     * @param listener L'écouteur
     */
    public void removeListener(Runnable listener) {  endListeners.remove(listener); }

    /**
     * Une classe représentant un objectif à atteindre, et sa distance depuis le dernier objectif
     */
    public static class Cible {
        protected final int etage;
        protected final ObjectifType objectif;
        protected final int distancePrecedent;

        /**
         * Crée une Cible
         * @param etage L'étage où est l'objectif
         * @param objectif L'objectif à atteindre
         * @param distancePrecedent La distance depuis l'objectif précédent
         */
        public Cible(int etage, ObjectifType objectif, int distancePrecedent) {
            this.etage = etage;
            this.objectif = objectif;
            this.distancePrecedent = distancePrecedent;
        }

        @Override
        public String toString() {
            return "(" + etage + ", " + objectif + ", " + distancePrecedent + ")";
        }
    }

    /**
     * Représente la mise à jour des données après qu'une pièce soit placée, et la pièce placée
     */
    public class Etat {
        public final Piece piece;
        protected final Coordonnees coords, prochainesCoords;
        protected final Mouvement[] mouvements;
        protected final int rotation, indiceCible, etage;
        protected final Cible cible;
        private final int score;

        /**
         * Crée un nouvel état
         * @param piece La pièce placée
         * @param coords Les coordonnées où la pièce a été placée
         * @param indiceCible L'indice correspondant à la cible recherchée dans listDistances
         * @param mouvements La pièce placée, après rotation
         * @param rotation Le nombre de fois où la pièce a été tournée
         * @param prochainesCoords Les coordonnées depuis lequelles repartir
         * @param etage L'étage sur lequel poursuivre le backtracking
         */
        private Etat(Piece piece, Coordonnees coords, int indiceCible, Mouvement[] mouvements, int rotation, Coordonnees prochainesCoords, int etage) {
            this.piece = piece;
            this.coords = coords;
            this.indiceCible = indiceCible;
            this.rotation = rotation;
            this.mouvements = mouvements;
            this.prochainesCoords = prochainesCoords;
            this.etage = etage;

            cible = listDistances.get(indiceCible);
            this.score = getScoreEtat(this);
        }

        @Override
        public boolean equals(Object o) {
            if (!(o instanceof Etat etat)) return false;
            return equals(etat.etage, etat.mouvements, etat.coords);
        }

        public boolean equals(int etage, Mouvement[] mouvements, Coordonnees coords) {
            return etage == this.etage && this.coords.equals(coords) && Utilitaires.memePiece(this.mouvements, mouvements);
        }

        @Override
        public String toString() {
            return "-----------------\n" +
                    "Pièce: " + piece +
                    "\nMouvements: " + Arrays.toString(mouvements) +
                    "\nEtage de fin: " + etage +
                    "\nCoords: " + coords +
                    "\nCoords de fin: " + prochainesCoords +
                    "\nCible actuelle: " + listDistances.get(indiceCible) + " [" + indiceCible + "]" +
                    "\nScore: " + score +
                    "\n-----------------";
        }
    }
}
