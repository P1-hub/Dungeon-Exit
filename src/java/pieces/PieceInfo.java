package pieces;

import utilitaire.Mouvement;

public class PieceInfo {
    public final Piece piece;
    public final int rotation;
    public final Mouvement[] mouvements;

    public PieceInfo(Piece piece, int rotation){
        this.piece = piece;
        this.rotation = rotation;
        this.mouvements = piece.rotation(rotation);
    }
}
