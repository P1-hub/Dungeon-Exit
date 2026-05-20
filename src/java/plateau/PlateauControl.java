package plateau;

import cases.Case;
import cases.CasePiece;
import cases.EscalierAction;
import niveau.Etage;
import niveau.Level;
import pieces.Piece;
import pieces.PieceInfo;
import utilitaire.Coordonnees;
import utilitaire.Mouvement;
import utilitaire.Rotation;
import view.Style;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.HashMap;
import java.util.Map;

public class PlateauControl{
    JPanel buttonPiece = new JPanel();
    static JPanel buttonMouvement = new JPanel();
    private int height;
    private int width;
    private Piece piecePlacement;
    private int nbRotations;
    private boolean flipHorizontal = false, flipVertical = false;
    private final Style style;
    private Plateau plateau;
    private Level niveau;
    private PlateauView view;
    private Map<Coordonnees, PieceInfo> infoMap = new HashMap<>();

    /**
     * Crée la partie contrôle du plateau
     * @param height La hauteur du plateau
     * @param width La largeur du plateau
     * @param plateau Le plateau
     * @param niveau Le niveau
     */
    public PlateauControl(int height, int width, Plateau plateau, Level niveau, Style style){
        this.height = height;
        this.width = width;
        this.style = style;
        this.plateau = plateau;
        this.niveau = niveau;
        buttonPiece.setPreferredSize(new Dimension(width,height/6));
        buttonMouvement.setPreferredSize(new Dimension(width/6,(height/3)*2));
        creationButtonPiece();
        creationButtonMouvement();
    }

    /**
     * Création des boutons pour les pièces et la rotation
     */
    public void creationButtonPiece(){
        buttonPiece.removeAll();
        Map<Piece, Integer> nbr = niveau.getNbrPieces();
        for(Map.Entry<Piece, Integer> entry : nbr.entrySet()){
            Piece piece = entry.getKey();
            int quantite = entry.getValue();
            if(quantite>0){
                JButton button = new JButton(piece.name()+" ("+quantite+")");
                button.addActionListener(e -> {
                    if (!niveau.getAllowPlacement()) return;
                    piecePlacement = piece;
                });
                buttonPiece.add(button);
            }
        }

        int piecesRestantes = niveau.getNbRestantesPosables();
        JLabel limitePiecesLabel = new JLabel("Limite: " + (piecesRestantes == -1 ? "NON" : piecesRestantes));
        limitePiecesLabel.setOpaque(true);
        if (niveau.getLimitePieces() == -1 || niveau.getNbRestantesPosables() > 0) {
            limitePiecesLabel.setBackground(Color.GREEN);
        } else {
            limitePiecesLabel.setBackground(Color.RED);
        }
        limitePiecesLabel.setFont(new Font("Arial", Font.BOLD, 16));
        limitePiecesLabel.setHorizontalAlignment(SwingConstants.CENTER);
        limitePiecesLabel.setPreferredSize(new Dimension(150, 30));
        buttonPiece.add(limitePiecesLabel);
    }

    public void creationButtonMouvement(){
        buttonMouvement.removeAll();
        
        JButton rotationButton = new JButton("rotation");
        rotationButton.addActionListener(e -> {
            if (!niveau.getAllowPlacement()) return;
            nbRotations++;
        });
        buttonMouvement.add(rotationButton, BorderLayout.NORTH);

        JButton symetrieHorizontale = new JButton("Sym horizontale");
        symetrieHorizontale.addActionListener(e -> {
            if (!niveau.getAllowPlacement()) return;
            flipHorizontal = !flipHorizontal;
        });
        buttonMouvement.add(symetrieHorizontale,BorderLayout.CENTER);

        JButton symetrieVerticale = new JButton("Sym verticale");
        symetrieVerticale.addActionListener(e -> {
            if (!niveau.getAllowPlacement()) return;
            flipVertical = !flipVertical;
        });
        buttonMouvement.add(symetrieVerticale,BorderLayout.SOUTH);
    }

    /**
     * Ajoute l'action listener correspondant à ce bouton
     * @param coords coordonnées du bouton qui correspondent au plateau
     * @param b Le bouton pour lequel ajouter le listener
     * @param c La case associée au bouton
     */
    public void addActionListener(Coordonnees coords, JButton b, Case c) {
        if (c instanceof CasePiece cp) {
            b.addActionListener(e -> {
                if (!niveau.getAllowPlacement()) return;
                PieceInfo info = infoMap.get(cp.getFirstCoords());
                if (info!=null){
                    if(plateau.retirerPiece(cp.getPiece(), cp.getRotation(), cp.getFirstCoords())) {
                        infoMap.remove(cp.getFirstCoords());
                        creationButtonPiece();
                    }
                }
            });
            return;
        }

        b.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (!niveau.getAllowPlacement()) return;
                Mouvement[] finalP = getCurrentRotation();
                if (finalP == null) return;
                plateau.visualisePiece(piecePlacement, finalP, coords);
            }
        
            @Override
            public void mouseExited(MouseEvent e) {
                plateau.resetVisualisation();
            }
        });


        b.addActionListener(e -> {
            if (!niveau.getAllowPlacement()) return;

            if(piecePlacement!=null && niveau.estPieceDispo(piecePlacement)) {
                boolean placementCorrect;

                Mouvement[] finalP = getCurrentRotation();

                if (piecePlacement.estPont()) {
                    placementCorrect = plateau.placerPiecePont(piecePlacement, finalP, coords);
                } else {
                    placementCorrect = plateau.placerPiece(piecePlacement, finalP, coords);
                }


                if (placementCorrect) {
                    PieceInfo info = new PieceInfo(piecePlacement, nbRotations);
                    infoMap.put(coords, info);
                    creationButtonPiece();
                    nbRotations = 0;
                    flipHorizontal = false;
                    flipVertical = false;
                    piecePlacement = null;
                    plateau.resetVisualisation();
                }
            }
        });

    }

    /**
     * Retourne la rotation de la pièce actuellement selectionnée par le joueur
     * @return la rotation de la pièce actuellement selectionnée par le joueur, ou {@code null} si le joueur n'a pas selectionné de pièce
     */
    public Mouvement[] getCurrentRotation() {
        if (piecePlacement == null) return null;

        Mouvement[] finalP = piecePlacement.rotation(nbRotations);

        if (flipVertical) finalP = Rotation.VERTICAL.apply(finalP);
        if (flipHorizontal) finalP = Rotation.HORIZONTAL.apply(finalP);
        return finalP;
    }

    /**
     * Vérifie si une case est un escalier et si c'est le cas fait le changement d'étage
     * @param coords Les coordonnées de la case à vérifier
     * @param action L'action à effectuer (-1 pour descendre, 1 pour monter)
     * @return true si le joueur a changé d'étage, false sinon
     */
    public boolean actionEscalier(Coordonnees coords, EscalierAction action){
        if(niveau.getEtageActuel().estEscalier(coords)){
            int dest = niveau.getEtageActuelNum();

            if (action == EscalierAction.DESCENDRE) dest = Math.max(dest - 1, 0);
            else dest = Math.min(dest + 1, niveau.getNbEtages() - 1);

            if (dest == niveau.getEtageActuelNum()) return false;

            if(niveau.changerEtage(dest)){
                Etage etage = niveau.getEtageActuel();
                Plateau nPlateau = etage.getPlateau();
                this.plateau = nPlateau;
                view.setPlateau(plateau);
                nPlateau.setPlateauView(view);
                nPlateau.setPlateauControl(this);
                return true;
            }
        }
        return false;
    }

    /**
     * Permet d'avoir le JPanel contenant les boutons
     * @return Le JPanel
     */
    public JPanel getButtonPiece(){
        return buttonPiece;
    }

    /**
     * Permet d'avoir le JPanel contenant les boutons de mouvement de piece, ex : rotation
     * @return Le JPanel
     */
    public JPanel getButtonMouvement(){
        return buttonMouvement;
    }

    /**
     * permet de set le vu du plateau
     * @param pl la vu du plateau
     */
    public void setPlateauView(PlateauView pl){
        view=pl;
    }
}