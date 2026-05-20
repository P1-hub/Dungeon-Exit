package niveau;

import aides.Aide;
import aides.pathfinding.PathFindExclusion;
import aides.pathfinding.PathFinding;
import cases.ObjectifType;
import pieces.Piece;
import plateau.PlacementListener;
import plateau.Plateau;
import utilitaire.Coordonnees;
import utilitaire.Mouvement;
import utilitaire.Pair;
import utilitaire.listeners.Listenable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Level implements Listenable<LevelPlacementListener> {
    private final TypeDeNiveau type;
    private final String nom;
    private final HashMap<Integer, Etage> etages = new HashMap<>();
    private int etageActuel;
    private final int numero;
    private final List<LevelPlacementListener> placementListeners = new ArrayList<>();
    private Map<Piece, Integer> nbrPiecesPossibles = new HashMap<>();
    private Aide aide;
    private int pieceLimite = -1;
    private int piecesUtilises = 0;
    private int nbMouvements = 0;
    private final HashMap<Integer,List<Coordonnees>> casesVues = new HashMap<>();
    private boolean estFini = false;
    private boolean allowPlacement = true;

    /**
     * Crée un niveau avec son nom
     * @param nom Nom du niveau
     * @param num Numéro du niveau
     * @param type Le type du niveau
     */
    public Level(String nom, int num, TypeDeNiveau type){
        this.nom = nom;
        this.etageActuel = 0;
        this.numero = num;
        this.type = type;
    }

    /**
     * Permet d'obtenir le nom du niveau
     * @return Le nom du niveau
     */
    public String getNom(){
        return nom;
    }

    /**
     * Permet d'obtenir le nombre d'étages
     * @return Le nombre d'étages
     */
    public int getNbEtages(){
        return etages.size();
    }

    /**
     * Permet d'ajouter un étage à la liste d'étages
     * @param etage L'étage à ajouter
     */
    public void ajouterEtage(Etage etage) {
        if (getEtage(etage.getEtage()) != null) throw new IllegalArgumentException("Il y a déjà un étage au niveau " + etage.getEtage());
        etages.put(etage.getEtage(), etage);
        casesVues.put(etage.getEtage(), new ArrayList<>());
        etage.getPlateau().addListener(new PlacementListener() {
                @Override
                public void onPlace(Piece p, Mouvement[] rot, Coordonnees coords) {
                    estFini = estFini();
                    Level.this.utiliserPiece(p);
                    Level.this.onPlace(etage.getEtage(), p, rot, coords);
                    Level.this.onRun();
                }

                @Override
                public void onRemove(Piece p, Mouvement[] rot, Coordonnees coords) {
                    estFini = estFini();
                    Level.this.recupererPiece(p);
                    Level.this.onRemove(etage.getEtage(), p, rot, coords);
                    Level.this.onRun();
                }
            }
        );
    }

    /**
     * Retire tout les listeners associés
     */
    public void unregister() {
        if (aide != null) aide.unregister();
    }

    /**
     * Permet d'obtenir l'étage actuel
     * @return L'étage actuel
     */
    public Etage getEtageActuel() { return getEtage(etageActuel); }

    /**
     * Permet d'obtenir un étage à partir du numéro de l'étage
     * @param n Le numéro de l'étage
     * @return L'étage qui correspond au numéro en entrée
     */
    public Etage getEtage(int n) {
        return etages.get(n);
    }

    /**
     * Permet le changement d'étage actuel
     * @param n Le numéro de l'étage où se rendre
     * @return {@code true} si le changement d'étage a pu être fait, {@code false} sinon
     */
    public boolean changerEtage(int n) {
        if (getEtage(n) != null) {
            etageActuel = n;
            return true;
        }
        return false;
    }

    /**
     * Permet d'obtenir le numero du niveau
     * @return Le numero du niveau
     */
    public int getNum() { return numero; }

    /**
     * Savoir si tous les étages sont terminés
     * @return {@code true} si tous les objectifs des étages sont atteint dans l'ordre, et qu'il y a une sortie sur l'un des plateaux, {@code false} sinon.
     */
    private boolean estFini() {
        casesVues.values().forEach(List::clear);
        ObjectifType obj = ObjectifType.PORTE;
        Pair<Integer, Coordonnees> locPorte = getLocation(ObjectifType.PORTE);
        if (locPorte == null) return false;
        int etage = locPorte.getFirst();
        Coordonnees coords = locPorte.getSecond();
        casesVues.get(etage).add(coords);

        List<Coordonnees> vuPrecedent = new ArrayList<>();

        while(obj!=null && obj!=ObjectifType.ESCALIER){
            ObjectifType objsuivant = obj.getSuivant();
            if(objsuivant==null || objsuivant==ObjectifType.ESCALIER){
                return true;
            }
            Pair<Integer, Coordonnees> suivant = getLocation(objsuivant);
            if (suivant==null) return false;
            int etageSuivant = suivant.getFirst();
            Coordonnees coordSuivant = suivant.getSecond();

            Plateau plateau = etages.get(etage).getPlateau();
            if(etage!=etageSuivant){
                Coordonnees locEscalier = plateau.getLocation(ObjectifType.ESCALIER);
                if (locEscalier == null) throw new InvalidLevelException("Le niveau contient des objectifs sur différent plateaux, mais il n'y pas d'escalier au niveau " + etage);
                PathFindExclusion chemin = new PathFindExclusion(coords, locEscalier, plateau, vuPrecedent);
                casesVues.get(etage).addAll(chemin.getVisited());
                if (!chemin.existeChemin()) return false;

                Plateau plateauSuivant = etages.get(etageSuivant).getPlateau();
                Coordonnees locSuivant = plateauSuivant.getLocation(ObjectifType.ESCALIER);
                if (locSuivant == null) throw new InvalidLevelException("Le niveau contient des objectifs sur différent plateaux, mais il n'y pas d'escalier au niveau " + etage);
                PathFinding cheminSuivant = new PathFinding(locSuivant, coordSuivant, plateauSuivant);
                casesVues.get(etageSuivant).addAll(cheminSuivant.getVisited());
                if (!cheminSuivant.existeChemin()) return false;

                vuPrecedent = cheminSuivant.getVisited();
                coords = coordSuivant;
                etage = etageSuivant;
            }else{
                PathFindExclusion chemin = new PathFindExclusion(coords, coordSuivant, plateau, vuPrecedent);
                casesVues.get(etage).addAll(chemin.getVisited());
                if (!chemin.existeChemin()) return false;

                vuPrecedent = chemin.getVisited();
                coords = coordSuivant;
            }
            obj = objsuivant;
        }
        return true;
    }

    /**
     * Savoir si le niveau est fini
     * @return {@code true} si le niveau est fini, {@code false}
     */
    public boolean getEstFini() { return estFini; }

    /**
     * Retourne la liste des cases vu lors de la dernière vérification du chemin
     * @return Les cases vu
     */
    public Map<Integer, List<Coordonnees>> getCasesVu() { return casesVues; }

    /**
     * Récupère la location d'un objectif
     * @param obj L'objectif pour lequel savoir la location
     * @return Une paire (# étage, coords) si la location existe, ou {@code null} s'il est présent sur aucun plateau.
     */
    public Pair<Integer, Coordonnees> getLocation(ObjectifType obj) {
        for (Etage e : etages.values()){
            Coordonnees objCoord = e.getPlateau().getLocation(obj);
            if(objCoord!=null) return new Pair<>(e.getEtage(), objCoord);
        }
        return null;
    }

    /**
     * Récupère la location des escaliers sur tous les étages
     * @return HashMap sous forme (# étage): Coordonnées, donnant les coordonnées de l'escalier à l'étage #
     */
    public HashMap<Integer, Coordonnees> getLocationEscaliers() {
        HashMap<Integer, Coordonnees> res = new HashMap<>();
        for (Etage e : etages.values()){
            Coordonnees loc = e.getPlateau().getLocation(ObjectifType.ESCALIER);
            if(loc!=null) res.put(e.getEtage(), loc);
        }
        return res;
    }

    /**
     * Permet d'obtenir le numéro de l'étage actuel
     * @return Le numéro de l'étage actuel
     */
    public int getEtageActuelNum() { return etageActuel; }

    /**
     * Initialise les pièces disponibles pour le niveau
     * @param nbr Map contenant les pièces et quantité disponible
     */
    public void initNbrPiecesPossibles(Map<Piece, Integer> nbr){
        this.nbrPiecesPossibles = new HashMap<>(nbr);
    }

    /**
     * Utilise une pièce du niveau
     * @param piece La pièce à utiliser
     * @return Vrai si la pièce a pu être utilisée, faux sinon
     */
    public boolean utiliserPiece(Piece piece){
        if (pieceLimite >= 0 && piecesUtilises >= pieceLimite) return false;
        int nbr = nbrPiecesPossibles.getOrDefault(piece, 0);
        if(nbr>0){
            nbrPiecesPossibles.put(piece, nbr-1);
            piecesUtilises++;
            nbMouvements++;
            return true;
        }
        return false;
    }

    /**
     * Permet d'avoir les pièces disponibles avec leur quantité
     * @return La map des pièces disponibles et leur quantité
     */
    public Map<Piece, Integer> getNbrPieces(){
        return nbrPiecesPossibles;
    }

    /**
     * Retourne une copie des étages du plateau
     * @return Une copie des étages du plateau
     */
    public HashMap<Integer, Etage> getEtages() {
        return new HashMap<>(etages);
    }


    /**
     * Vérifie si la pièce est encore disponible
     * @param piece La pièce à vérifier
     * @return Vrai si la pièce est disponible, faux sinon
     */
    public boolean estPieceDispo(Piece piece){
        if (pieceLimite >= 0 && piecesUtilises >= pieceLimite) return false;
        return nbrPiecesPossibles.getOrDefault(piece, 0) > 0;
    }

    /**
     * Récupère une pièce
     * @param piece La pièce à récupérer
     */
    public void recupererPiece(Piece piece){
        int quantite = nbrPiecesPossibles.getOrDefault(piece, 0);
        nbrPiecesPossibles.put(piece, quantite+1);
        piecesUtilises--;
        nbMouvements++;
    }

    /**
     * Permet de définir la limite de pièces (-1 pour aucune limite(par défaut), 0 pour aucune pièce, >0 pour une limite de pièces)
     * @param limite La limite de pièces
     */
    public void setLimitePieces(int limite){
        this.pieceLimite = limite;
    }

    /**
     * Permet d'obtenir la limite de pièces
     * @return La limite de pièces
     */
    public int getLimitePieces(){
        return pieceLimite;
    }

    /**
     * Permet d'avoir le nombre de pièces que l'on peut encore placer
     * @return le nombre de pièces que l'on peut encore placer
     */
    public int getNbRestantesPosables() {
        if (pieceLimite == -1) return -1;
        return pieceLimite - piecesUtilises;
    }

    /**
     * Permet d'avoir le nombre de pièces utilisées
     * @return le nombre de pièces utilisées
     */
    public int getNbPlace() { return piecesUtilises; }

    /**
     * Permet d'avoir le nombre de pièces placées et retirées
     * @return le nombre de pièces placées et retirées
     */
    public int getNbMouvements() { return nbMouvements; }

    /**
     * Permet de définir si le joueur peut placer des pièces dans le niveau
     * @param allowPlacement {@code true} si le joueur peut placer, {@code false} sinon
     */
    public void setAllowPlacement(boolean allowPlacement) { this.allowPlacement = allowPlacement; }

    /**
     * Permet de savoir si le joueur peut placer des pièces dans le niveau
     * @return  {@code true} si le joueur peut placer, {@code false} sinon
     */
    public boolean getAllowPlacement() { return allowPlacement; }

    public TypeDeNiveau getType() { return type; }

    /**
     * Crée une aide
     * @see Aide
     */
    public void creationAide() { aide = new Aide(this); }
    public Aide getAide() { return aide; }

    /* ------------------------
     * Listeners
     * ------------------------ */

    /**
     * Appelle tous les écouteurs lorsqu'une pièce est placée
     * @see LevelPlacementListener
     */
    protected void onPlace(int etage, Piece p, Mouvement[] piece, Coordonnees coords) {
        placementListeners.forEach(l -> l.onPlace(etage, p, piece, coords));
    }

    /**
     * Appelle tous les écouteurs lorsqu'une pièce est retirée
     * @see LevelPlacementListener
     */
    protected void onRemove(int etage, Piece p, Mouvement[] piece, Coordonnees coords) {
        placementListeners.forEach(l -> l.onRemove(etage, p, piece, coords));
    }

    /**
     * Appelle tous les écouteurs lorsqu'une pièce est placée ou retirée
     */
    protected void onRun() { placementListeners.forEach(LevelPlacementListener::run); }


    /**
     * Ajoute un écouteur, qui sera appellé lorsqu'une pièce est jouée sur l'un des plateaux
     * @param r L'écouteur
     * @see LevelPlacementListener
     */
    @Override
    public void addListener(LevelPlacementListener r) { placementListeners.add(r); }

    /**
     * Retire un écouteur, qui sera appellé lorsqu'une pièce est jouée sur l'un des plateaux
     * @param r L'écouteur
     * @see LevelPlacementListener
     */
    @Override
    public void removeListener(LevelPlacementListener r) { placementListeners.remove(r); }


}
