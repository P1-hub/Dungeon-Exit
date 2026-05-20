package plateau;

import aides.pathfinding.PathFindCheminPartiel;
import aides.pathfinding.PathFinding;
import cases.*;
import pieces.Piece;
import utilitaire.Coordonnees;
import utilitaire.Mouvement;
import utilitaire.Rotation;
import utilitaire.Utilitaires;
import utilitaire.listeners.Listenable;

import java.awt.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Plateau implements Listenable<PlacementListener> {
    private final int taille_plateau;
    public Case[][] plateau;
    private final Map<Mouvement[], Coordonnees> piecePlacees = new HashMap<>();
    private final Map<ObjectifType, Coordonnees> objectifs = new HashMap<>();
    private PlateauView plateauView;
    private PlateauControl plateauControl;
    private final List<PlacementListener> listeners = new ArrayList<>();

    /**
     * Crée le plateau de dimensions taille_plateau
     * @param taille_plateau La dimension du plateau
     */
    public Plateau(int taille_plateau) {
        this.taille_plateau = taille_plateau;
        this.plateau = new Case[taille_plateau][taille_plateau];

        for (int i = 0; i < taille_plateau; i++) {
            for (int j = 0; j < taille_plateau; j++) {
                plateau[i][j] = Case.instance;
            }
        }
    }

    /**
     * Ajoute l'objectif donné en argument au plateau
     *
     * @param type Le type d'objectif à ajouter
     * @param c Coordonnées de l'objectif
     * @throws IllegalArgumentException si les coordonnées fournies sont hors du plateau
     */
    public void ajouterObjectif(ObjectifType type, Coordonnees c){
        if (!isWithinBounds(c)) throw new IllegalArgumentException("Les coordonnées donnés sont hors du plateau");

        // Crée l'objectif et le placer dans le plateau
        Objectif obj = new Objectif(type);
        setCase(c, obj);
        objectifs.put(type, c);
    }

    /**
     * Renvoie la case aux coordonnées fournies
     * @param c Les coordonnées de la case
     * @return La case aux coordonnées données
     * @throws IllegalArgumentException si les coordonnées fournies sont hors du plateau
     */
    public Case getCase(Coordonnees c) {
        if (!isWithinBounds(c)) throw new IllegalArgumentException("Les coordonnées donnés sont hors du plateau");
        return this.plateau[c.getX()][c.getY()];
    }

    /**
     * Définit une case aux coordonnées fournies
     * @param coords Les coordonnées de la case à remplacer
     * @param c La case à mettre
     * @throws IllegalArgumentException si les coordonnées fournies sont hors du plateau
     */
    public void setCase(Coordonnees coords, Case c) {
        if (!isWithinBounds(coords)) throw new IllegalArgumentException("Les coordonnées donnés sont hors du plateau");
        plateau[coords.getX()][coords.getY()] = c;
    }

    /**
     * Renvoie true si les coordonnées fournis sont dans le plateau
     * @param c Les coordonnées à tester
     * @return {@code true} si les coordonnées sont dans le plateau, {@code false} sinon
     */
    public boolean isWithinBounds(Coordonnees c) {
        return !(c.getX() < 0 || c.getX() >= taille_plateau || c.getY() < 0 || c.getY() >= taille_plateau);
    }

    /**
     * Retourne les cases orthogonalement adjacentes aux coordonnées données
     * @param c Les coordonnées
     * @return Les cases orthogonalement adjacentes
     */
    public List<Case> getCasesAdjacentes(Coordonnees c) { return getKeyCasesAdjacentes(c).values().stream().toList(); }

    /**
     * Retourne les cases orthogonalement adjacentes aux coordonnées données
     * @param c Les coordonnées
     * @return Les cases orthogonalement adjacentes
     */
    public HashMap<Mouvement, Case> getKeyCasesAdjacentes(Coordonnees c) {
        if (!isWithinBounds(c)) throw new IllegalArgumentException("Les coordonnées données sont hors du plateau");
        HashMap<Mouvement, Case> cases = new HashMap<>();
        for (Mouvement m : Mouvement.values()) {
            try {
                cases.put(m, getCase(c.decale(m.deplacement)));
            } catch (IllegalArgumentException ignored) {}
        }
        return cases;
    }

    /**
     * Vérifie si les objectifs sont accessibles dans l'ordre définit par ObjectifsType
     * @return {@code true} si tous les objectifs sont accessibles dans l'ordre, {@code false} sinon.
     * @see ObjectifType
     */
    public boolean verificationObjectifs() {
        Coordonnees prev = null;
        for (ObjectifType obj : ObjectifType.values()) {

            Coordonnees coords = objectifs.get(obj);
            if (coords == null) continue;

            if (prev != null) {
                PathFinding sol = new PathFinding(prev, coords, this);
                if (sol.getFirstSol() == null) return false;
            }
            prev = coords;
        }

        return true;
    }

    /**
     * Retourne les coordonnées de l'objectif donné
     * @param o L'objectif pour lequel on veut savoir ses coordonnées
     * @return Les coordonnées de l'objectif, ou {@code null} s'il n'y est pas
     * @see Coordonnees
     */
    public Coordonnees getLocation(ObjectifType o) {
    	return objectifs.get(o);
    }

    @Override
    public String toString() {
        StringBuilder res = new StringBuilder();
        for (int i = 0; i < taille_plateau; i++) {
            for (int j = 0; j < taille_plateau; j++) {
                String add = (plateau[j][i] == null) ? "." : plateau[j][i].toString();
                res.append(add);
            }
            res.append("\n");
        }

        return res.toString();
    }

    /**
     * Savoir si la pièce peut être placée aux coordonnées données
     * @param mouvements La pièce à placer
     * @param c Les coordonnées où placer la pièce
     * @return {@code true} si la pièce peut être placée à cet endroit, {@code false} sinon
     */
    public boolean peutEtrePlace(Mouvement[] mouvements, Coordonnees c) {
        if (!isWithinBounds(c)) return false;
        if (mouvements.length == 0) return true;

        // Vérifie les adjacences sur la case du début
        if (!verificationAdjacence(c, 2)) return false;

        boolean isFirst = true;
        List<Coordonnees> seen = new ArrayList<>();
        for (int i = 0; i < mouvements.length; i++) {
            Mouvement m = mouvements[i];

            if (!isWithinBounds(c)) return false;
            if (!getCase(c).canPlaceOn()) return false;

            // Compte les cases pièces autour, si > 1, alors on ne peut pas placer là
            HashMap<Mouvement, Case> cases = getKeyCasesAdjacentes(c);
            long adj = cases.values().stream().filter(Case::bloquePlacement).count();
            int offset = (isFirst) ? 0 : 1;

            if (adj + offset >= 3) return false;
            if (adj + offset == 2 && (i != mouvements.length - 1 || (!peutBoucler() && !estConnectionValide(c, cases, seen)))) return false;

            isFirst = false;
            seen.add(c);
            c = c.decale(m.deplacement);
        }

        // Vérifie les adjacences sur la case de fin
        return verificationAdjacence(seen.getLast(), 2);
    }

    /**
     * Indique si le joueur peut faire une boucle sur cet étage
     * @return {@code true} si le joueur peut faire une boucle sur cet étage, {@code false} sinon
     */
    private boolean peutBoucler() {
        if (getLocation(ObjectifType.SORTIE) != null) return false;
        return getLocation(ObjectifType.PORTE) == null;
    }

    /**
     * Vérifie que le nombre de cases pièces autour des coordonnées données soient < max
     * @param c Les coordonnées à verifier
     * @param max Le maximum de cases adjacentes qu'une case puisse avoir
     * @return {@code true} si toutes les cases autour des coordonnées remplissent la condition, {@code false} sinon
     */
    private boolean verificationAdjacence(Coordonnees c, int max) {
        for (Mouvement m : Mouvement.values()) {
            Coordonnees next = m.apply(c);
            if (!isWithinBounds(next)) continue;
            Case p = getCase(next);
            if (!(p instanceof CasePiece) & !(p instanceof Objectif)) continue;

            List<Case> cases = getCasesAdjacentes(next);
            long adj = cases.stream().filter(Case::bloquePlacement).count();

            // Si la case est une case porte, forcer la limite à 1
            if (p instanceof Objectif obj && obj.getObjectifsType() == ObjectifType.PORTE && adj >= 1) return false;
            if (adj >= max) return false;
        }

        return true;
    }

    /**
     * Indique si la case à placer est entre 2 bouts de chemin non connectés
     * @param c Les coordonnées du placement
     * @return {@code true} si c'est un coin, {@code false} sinon
     */
    private boolean estConnectionValide(Coordonnees c, HashMap<Mouvement, Case> cases, List<Coordonnees> seen) {
        List<Rotation> paires = List.of(Rotation.INVERSE, Rotation.ROTATION_90);
        for (Mouvement m : Mouvement.values()) {
            for (Rotation r : paires) {
                Mouvement pair = r.apply(m);

                Case c1 = cases.get(m);
                Case c2 = cases.get(pair);
                if (c1 == null || c2 == null) continue;

                boolean c1Bloque = c1.bloquePlacement() || seen.contains(m.apply(c));
                boolean c2Bloque = c2.bloquePlacement() || seen.contains(pair.apply(c));

                if (c1Bloque && c2Bloque) {
                    PathFindCheminPartiel chemin = new PathFindCheminPartiel(m.apply(c), pair.apply(c), this, seen);
                    if (chemin.getFirstSol() != null) return false;
                }
            }

        }
        return true;
    }

    /**
     * Place la pièce donnée en argument sur le plateau
     * @param p La pièce placée
     * @param mouvement Les mouvements de la pièce
     * @param c Les coordonnées où placer la pièce
     * @return {@code true} si la pièce a été placée, {@code false} sinon
     */
    public boolean placerPiece(Piece p, Mouvement[] mouvement, Coordonnees c) { return placerPiece(p, mouvement, c, true); }

    /**
     * Place la pièce donnée en argument sur le plateau
     * @param p La pièce placée
     * @param mouvement Les mouvements de la pièce
     * @param c Les coordonnées où placer la pièce
     * @param callListeners Si les écouteurs doivent être appelés
     * @return {@code true} si la pièce a été placée, {@code false} sinon
     */
    public boolean placerPiece(Piece p, Mouvement[] mouvement, Coordonnees c, boolean callListeners) {
        if (!peutEtrePlace(mouvement, c)) return false;
        Coordonnees finalC = c;
        for(Mouvement m : mouvement){
            setCase(c, new CasePiece(p, mouvement, finalC));
            c = c.decale(m.deplacement);
        }
        piecePlacees.put(mouvement, finalC);
        if (callListeners) listeners.forEach((l) -> l.onPlace(p, mouvement, finalC));
        return true;
    }

    /**
     * Retire une pièce déjà placée
     * @param p La pièce retirée
     * @param mouvement La pièce à retirer
     * @param c Les coordonnées où la pièce doit être retirée
     * @return {@code true} si la pièce a été retirée, {@code false} sinon
     */
    public boolean retirerPiece(Piece p, Mouvement[] mouvement, Coordonnees c) { return retirerPiece(p, mouvement, c, true); }

    /**
     * Retire une pièce déjà placée
     * @param p La pièce retirée
     * @param mouvement La pièce à retirer
     * @param c Les coordonnées où la pièce doit être retirée
     * @param callListeners si les écouteurs doivent être appelés
     * @return {@code true} si la pièce a été retirée, {@code false} sinon
     */
    public boolean retirerPiece(Piece p, Mouvement[] mouvement, Coordonnees c, boolean callListeners) {
        if (c == null) return false;
        Coordonnees finalC = c;
        for (Mouvement m : mouvement) {
            Case org = getCase(c) instanceof CasePont pont ? pont.getPieceOriginale() : Case.instance;
            setCase(c, org);
            c = c.decale(m.deplacement);
        }
        piecePlacees.remove(mouvement);
        if (callListeners) listeners.forEach(l -> l.onRemove(p, mouvement, finalC));
        return true;
    }

    /**
     * Ajoute un fossé sur le plateau aux coordonnées données
     * @param c Coordonnées où placer le fossé
     */
    public void ajouterFosse(Coordonnees c) { setCase(c, Fosse.instance); }

    /**
     * Vérifie si l'on peut placer ou non une pièce à des coordonnées données
     * @param c Coordonnées de la case à vérifier
     * @return True si l'on peut une pièce, false sinon
     */
    public boolean piecePosable(Coordonnees c, boolean pontEnjambe) {
        if (!isWithinBounds(c)) return false;
        return getCase(c).canPlaceOn() && verificationAdjacence(c, (pontEnjambe ? 3 : 2));
    }

    public boolean peutPoserPont(Mouvement[] piece, Coordonnees c) {
        if (piece == null || piece.length != 3) return false;
        Coordonnees milieu = c.decale(piece[0].deplacement);
        Coordonnees fin = milieu.decale(piece[1].deplacement);

        if (!isWithinBounds(milieu)) return false;
        Case m = getCase(milieu);
        if (m.bloquePont()) return false;
        boolean enjambe = m.bloquePlacement();
        if (!piecePosable(c, enjambe) || !piecePosable(fin, enjambe)) return false;

        long adjDebut = getCasesAdjacentes(c).stream().filter(Case::bloquePlacement).count();
        long adjFin = getCasesAdjacentes(fin).stream().filter(Case::bloquePlacement).count();

        if (!enjambe && (adjDebut >= 2 || adjFin >= 2)) return false;
        return adjDebut < 3 && adjFin < 3;
    }

    /**
     * Place un pont aux coordonnées donnés en argument sur le plateau
     * @param p La pièce placée
     * @param mouvement La pièce à placer (le pont)
     * @param c Les coordonées d'où placer le pont
     * @return true si la pièce a été placée, false sinon
     */
    public boolean placerPiecePont(Piece p, Mouvement[] mouvement, Coordonnees c) { return placerPiecePont(p, mouvement, c, true); }

    /**
     * Place un pont aux coordonnées donnés en argument sur le plateau
     * @param p La pièce placée
     * @param rot Les mouvements de la pièce
     * @param c Les coordonées d'où placer le pont
     * @param callListeners si les écouteurs doivent être appelés
     * @return true si la pièce a été placée, false sinon
     */
    public boolean placerPiecePont(Piece p, Mouvement[] rot, Coordonnees c, boolean callListeners) {
        if (!peutPoserPont(rot, c)) return false;

        Coordonnees milieu = c.decale(rot[0].deplacement);
        Coordonnees fin = milieu.decale(rot[1].deplacement);

        setCase(c, new CasePiece(p, rot, c));
        setCase(fin, new CasePiece(p, rot, c));
        setCase(milieu, new CasePont(p, rot, c, getCase(milieu)));

        piecePlacees.put(rot, c);
        if (callListeners) listeners.forEach((l) -> l.onPlace(p, rot, c));
        return true;
    }

    /**
     * Vérifie si une case est un pont
     * @param c Coordonnées de la case à vérifier
     * @return true si c'est un pont, false sinon
     */
    public boolean estPont(Coordonnees c){
        if(!isWithinBounds(c)){ return false; }
        Case caseActuelle = getCase(c);
        return caseActuelle instanceof CasePont;
    }

    /**
     * Renvoie la taille du plateau
     * @return la taille du plateau
     */
    public int getTaille() { return taille_plateau; }

    /**
     * Ajoute un écouteur, qui sera appelé lors du placement / retrait de pièces
     * @param l L'écouteur
     * @see PlacementListener
     */
    @Override
    public void addListener(PlacementListener l) { listeners.add(l); }


    /**
     * Retire un écouteur, qui sera appelé lors du placement / retrait de pièces
     * @param l L'écouteur
     * @see PlacementListener
     */
    @Override
    public void removeListener(PlacementListener l) { listeners.remove(l); }

    /**
     * Permet le la vue du plateau dans la partie modèle
     * @param pl La vue du plateau
     */
    public void setPlateauView(PlateauView pl){
        this.plateauView = pl;
    }
    
    /**
     * Permet de connaître les pièces placées
     * @return Une copie du HashMap des pièces placées sur le plateau
     */
    public Map<Mouvement[], Coordonnees> getPiecesPlacees(){
        return new HashMap<>(piecePlacees);
    }

    /**
     * Permet de lié le control du plateau au modèle
     * @param pl Le control du plateau
     */
    public void setPlateauControl(PlateauControl pl){
        this.plateauControl=pl;
    }

    /**
     * Permet d'obtenir le control du plateau
     * @return Le control du plateau
     */
    public PlateauControl getPlateauControl(){
        return plateauControl;
    }

    /**
     * Permet d'obtenir la vue du plateau
     * @return La vue du plateau
     */
    public PlateauView getPlateauView(){
        return plateauView;
    }

    /**
     * Appel setCaseVisualise sur chaque case que la pièce à placer va prendre, en fonction de sa forme
     * @param mouvement Mouvements de la pièce
     * @param c Coordonnées de la pièce
     */
    public void visualisePiece(Piece p, Mouvement[] mouvement, Coordonnees c) {
        boolean peutEtrePlacee = (p.estPont()) ? peutPoserPont(mouvement, c) : peutEtrePlace(mouvement, c);
        Color color = (peutEtrePlacee) ? new Color(0, 0, 255, 100) : new Color(255, 0, 0, 100);
        try {
            if (getCase(c) instanceof Objectif) return;
        } catch (IllegalArgumentException ignored) { return; }

        for(Mouvement m : mouvement){
            plateauView.setCaseVisualise(c, color);
            c = c.decale(m.deplacement);
        }
    }

    /**
     * Définit un nouveau plateau depuis lequel récuperer les données, et met à jour l'affichage
     */
    public void resetVisualisation() {
        if (plateauView != null) {
            plateauView.resetOverlay();
        }
    }

    public Case[][] getCases() { return plateau; }

    /**
     * Crée une copie des cases du plateau
     * @return Un nouveau plateau avec les mêmes cases
     */
    public Plateau getCopieCases() {
        Plateau p = new Plateau(taille_plateau);
        for (int i = 0; i < taille_plateau; i++) {
            for (int j = 0; j < taille_plateau; j++) {
                Coordonnees c = new Coordonnees(i, j);
                Case org = getCase(c);
                if (org instanceof Objectif obj) {
                    p.ajouterObjectif(obj.getObjectifsType(), c);
                    continue;
                }
                Case copie = getCase(c).clone();
                p.setCase(c, copie);
            }
        }

        return p;
    }

    /**
     * Savoir si un objectif est à proximité des coordonnées données
     * @param c Les coordonnées à tester
     * @return {@code true} si une case objectif se trouve à coté (diagonales incluses), {@code false} sinon
     */
    public boolean objectifAdjacent(Coordonnees c){
        List<Case> adj = getCasesAdjacentes(c);
        for(Case ca : adj){
            if(ca instanceof Objectif) return true;
        }
        for(Coordonnees d : Utilitaires.changementsDiagonal){
            if(this.isWithinBounds(c.decale(d))){
                if(this.getCase(c.decale(d)) instanceof Objectif) return true;
            }
        }
        return false;
    }
}
