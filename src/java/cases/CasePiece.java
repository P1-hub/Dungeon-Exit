package cases;

import pieces.Piece;
import utilitaire.Coordonnees;
import utilitaire.Mouvement;

/**
 * Représente une case sur laquelle une pièce a été placée.
 */
public class CasePiece extends Case {
    private final Piece p;
    private final Mouvement[] rot;
    private final Coordonnees firstCoords;

    /**
     * Crée une nouvelle case Pièce
     * @param p La pièce placée
     * @param rot Les mouvements de la pièce placée
     * @param firstCoords Les coordonnées de la première case placée
     */
    public CasePiece(Piece p, Mouvement[] rot, Coordonnees firstCoords) {
        super(false, true, false, "case_piece.png");
        this.p = p;
        this.rot = rot;
        this.firstCoords = firstCoords;
    }

    /**
     * Crée une nouvelle case Pièce
     * @param p La pièce placée
     * @param rot Les mouvements de la pièce placée
     * @param firstCoords Les coordonnées de la première case placée
     * @param bloquePont {@code true} si un pont peut être placé par-dessus, {@code false} sinon
     * @param image L'image de la case
     */
    protected CasePiece(Piece p, Mouvement[] rot, Coordonnees firstCoords, boolean bloquePont, String image) {
        super(false, true, bloquePont, image);
        this.p = p;
        this.rot = rot;
        this.firstCoords = firstCoords;
    }

    @Override
    public String toString() { return "■"; }

    public Piece getPiece() { return p; }
    public Mouvement[] getRotation() { return rot; }
    public Coordonnees getFirstCoords() { return firstCoords; }

    @Override
    public CasePiece clone() {
        return new CasePiece(p, rot, firstCoords);
    }
}
