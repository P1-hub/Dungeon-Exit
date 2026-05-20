package niveau;

import pieces.Piece;
import utilitaire.Coordonnees;
import utilitaire.Mouvement;

import java.util.EventListener;

public interface LevelPlacementListener extends EventListener {

    /**
     * Est appelé lorsqu'une pièce est placée
     * @param etage L'étage où la pièce a été placée
     * @param p La pièce qui a été placée
     * @param rot Les mouvements de la pièce
     * @param coords Les coordonnées où elle a été placée
     */
    default void onPlace(int etage, Piece p, Mouvement[] rot, Coordonnees coords) {}

    /**
     * Est appelé lorsqu'une pièce est retirée
     * @param etage L'étage où la pièce a été retirée
     * @param p La pièce qui a été retirée
     * @param rot Les mouvements de la pièce
     * @param coords Les coordonnées où elle a été retirée
     */
    default void onRemove(int etage, Piece p, Mouvement[] rot, Coordonnees coords) {}

    default void run() {}

}
