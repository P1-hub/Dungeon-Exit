package cases;

import pieces.Piece;
import utilitaire.Coordonnees;
import utilitaire.Mouvement;

/**
 * Une case contenant un pont
 * @see Case
 */
public class CasePont extends CasePiece {
    private final Case pieceOriginale;

    /**
     * Crée une case Pont
     */
    public CasePont(Piece p, Mouvement[] piece, Coordonnees c, Case pieceOriginale) {
        super(p, piece, c, true, "case_piece.png");
        this.pieceOriginale = pieceOriginale;
    }

    /**
     * Récupère la case originale qui était sous le pont avant le placement de celui-ci
     * @return la case originale qui était sous le pont avant le placement de celui-ci
     * @see Case
     */
    public Case getPieceOriginale() { return pieceOriginale; }

    @Override
    public CasePont clone() {
        return new CasePont(super.getPiece(), super.getRotation(), super.getFirstCoords(), pieceOriginale);
    }

}