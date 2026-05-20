package plateau;

import pieces.Piece;
import utilitaire.Coordonnees;
import utilitaire.Mouvement;

import java.util.EventListener;

/**
 * Une interface pour les écouteurs des placements de pièce du Plateau.
 * @see Plateau
 */
public interface PlacementListener extends EventListener {

    /**
     * Est appelé lorsqu'une pièce est placée
     * @param p La pièce qui a été placée
     * @param rot La pièce placée après rotation
     * @param coords Les coordonnées où elle a été placée
     */
    default void onPlace(Piece p, Mouvement[] rot, Coordonnees coords) {}

    /**
     * Est appelé lorsqu'une pièce est retirée
     * @param p La pièce qui a été retirée
     * @param rot La pièce retirée après rotation
     * @param coords Les coordonnées où elle a été retirée
     */
    default void onRemove(Piece p, Mouvement[] rot, Coordonnees coords) {}
}
