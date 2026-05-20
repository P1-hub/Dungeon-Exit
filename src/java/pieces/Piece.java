package pieces;

import utilitaire.Coordonnees;
import utilitaire.Mouvement;
import utilitaire.Rotation;

/**
 * Enumération des pièces du jeu
 */
public enum Piece{
    L4x2(Mouvement.BAS, Mouvement.BAS, Mouvement.BAS, Mouvement.DROITE, Mouvement.DROITE),
    L3x2(Mouvement.BAS, Mouvement.BAS, Mouvement.DROITE, Mouvement.DROITE),
    L3x3(Mouvement.HAUT, Mouvement.HAUT, Mouvement.DROITE, Mouvement.DROITE, Mouvement.DROITE),
    L2x2(Mouvement.BAS, Mouvement.DROITE, Mouvement.DROITE),
    Baton5x1(Mouvement.DROITE, Mouvement.DROITE, Mouvement.DROITE, Mouvement.DROITE, Mouvement.DROITE),
    Baton4x1(Mouvement.DROITE, Mouvement.DROITE, Mouvement.DROITE, Mouvement.DROITE),
    Baton3x1(Mouvement.DROITE, Mouvement.DROITE, Mouvement.DROITE),
    Baton2x1(Mouvement.DROITE, Mouvement.DROITE),
    Baton1x3x1(Mouvement.HAUT, Mouvement.DROITE, Mouvement.DROITE, Mouvement.HAUT, Mouvement.DROITE),
    Baton2x3(Mouvement.BAS, Mouvement.DROITE, Mouvement.BAS, Mouvement.BAS, Mouvement.BAS),
    C(Mouvement.GAUCHE, Mouvement.BAS, Mouvement.BAS, Mouvement.DROITE, Mouvement.DROITE),
    S(Mouvement.GAUCHE, Mouvement.BAS, Mouvement.GAUCHE, Mouvement.GAUCHE),
    Escalier(Mouvement.HAUT, Mouvement.DROITE, Mouvement.HAUT, Mouvement.DROITE, Mouvement.DROITE),
    Carre1(Mouvement.DROITE),
    Pont3x1(Mouvement.DROITE, Mouvement.DROITE, Mouvement.DROITE);
    

    public final Mouvement[] mouvements;

    Piece(Mouvement... mouvements) {
        this.mouvements = mouvements;
    }

    /**
     * Permet de faire une rotation de la pièce
     * @return les mouvements de la pièce après rotation
     */
    public Mouvement[] rotation(int nbRotations) {
        nbRotations = nbRotations % 4;
        Mouvement[] nwMouvements = new Mouvement[mouvements.length];
        for (int i = 0; i < mouvements.length; i++) {
            nwMouvements[i] = mouvements[i].rotation90n(nbRotations);
        }
        return nwMouvements;
    }

    public Mouvement[] symetrieHorizontale() { return Rotation.HORIZONTAL.apply(mouvements); }
    public Mouvement[] symetrieVerticale() { return Rotation.VERTICAL.apply(mouvements); }

    /**
     * Retourne le changement des coordonnées x et y après déplacement sur la pièce
     * @return le changement des coordonnées x et y après déplacement sur la pièce sous forme (x, y)
     */
    public Coordonnees getChangementCoords() {
        int changeX = 0, changeY = 0;
        for (Mouvement m : mouvements) {
            changeX += m.dx;
            changeY += m.dy;
        }
        return new Coordonnees(changeX, changeY);
    }

    /**
     * Permet de savoir si la pièce est un pont
     * @return true si c'est un pont, false sinon
     */
    public boolean estPont(){
        return this==Pont3x1;
    }
}
