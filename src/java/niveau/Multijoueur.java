package niveau;

import lancement.JeuModel;
import pieces.Piece;
import plateau.PlateauControl;
import plateau.PlateauView;
import utilitaire.Coordonnees;
import utilitaire.Mouvement;
import utilitaire.Utilitaires;
import view.PanelBackground;

import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;

public class Multijoueur {
    private final Level niveau;
    private final Level niveauj1;
    private final Level niveauj2;
    private final JeuModel jeu;
    private boolean tourj1 = true;
    private JLabel joueur;
    private Map<Piece, Integer> piecesJ1;
    private Map<Piece, Integer> piecesJ2;
    private int etageActuelj1 = 0;
    private int etageActuelj2 = 0;
    private PlateauView plateauViewActuel;
    private boolean finij1 = false;
    private boolean finij2 = false;
    private long tempsDebutj1 = 0;
    private long tempsFinj1 = 0;
    private long tempsDebutj2 = 0;
    private long tempsFinj2 = 0;
    private int tempsj1 = 0;
    private int tempsj2 = 0;
    private int heightEcran;

    /**
     * Fait l'initialisation d'un niveau multijoueur
     * @param niveau Le niveau sur lequel vont joué les joueurs
     * @param jeu Le modèle du jeu 
     */
    public Multijoueur(Level niveau, JeuModel jeu){
        this.niveau = niveau;
        this.jeu = jeu;

        heightEcran=Toolkit.getDefaultToolkit().getScreenSize().height;

        piecesJ1 = new HashMap<>(niveau.getNbrPieces());
        piecesJ2 = new HashMap<>(niveau.getNbrPieces());

        this.niveauj1 = copyNiveau(niveau);
        this.niveauj2 = copyNiveau(niveau);

        joueur = new JLabel("Joueur 1");
        joueur.setFont(new Font("Arial", Font.BOLD, 20));
        joueur.setHorizontalAlignment(JLabel.CENTER);

        ajoutListeners();
        initPiecesJoueur();
        afficherPlateauActuel();
        tempsDebutj1 = System.currentTimeMillis();
    }

    /**
     * Permet la copie du niveau à jouer
     * @param niveau Le niveau qui est copié
     * @return Renvoie la copie du niveau
     */
    private Level copyNiveau(Level niveau){
        Level copie = new Level(niveau.getNom(), niveau.getNum(), TypeDeNiveau.MULTIJOUEUR);
        for(int i=0;i<niveau.getNbEtages();i++) {
            Etage etageOriginal = niveau.getEtage(i);
            Etage etageNouv = new Etage(i, etageOriginal.getPlateau().getTaille());
            for(int j=0;j<etageOriginal.getPlateau().getTaille();j++) {
                for(int h=0;h<etageOriginal.getPlateau().getTaille();h++) {
                    Coordonnees coords = new Coordonnees(j, h);
                    if(etageOriginal.getPlateau().getCase(coords) instanceof cases.Objectif obj){
                        etageNouv.getPlateau().ajouterObjectif(obj.getObjectifsType(), coords);
                    }
                    if(etageOriginal.getPlateau().getCase(coords) instanceof cases.Fosse){
                        etageNouv.getPlateau().ajouterFosse(coords);
                    }
                    if(etageOriginal.estEscalier(coords)){
                        etageNouv.ajouterEscalier(coords);
                    }
                }
            }
            copie.ajouterEtage(etageNouv);
        }
        copie.initNbrPiecesPossibles(niveau.getNbrPieces());
        copie.setLimitePieces(niveau.getLimitePieces());
        return copie;
    }

    /**
     * Ajoute les listeners pour le niveau des 2 joueurs
     */
    private void ajoutListeners(){
        niveauj1.addListener(new LevelPlacementListener() {
            @Override
            public void onPlace(int etage, Piece p, Mouvement[] rot, Coordonnees coords){
                if(tourj1 && !finij1){
                    etageActuelj1 = etage;
                    utiliserPiece(p, piecesJ1);
                    synchroPiece();
                    SwingUtilities.invokeLater(() -> changerJoueur());
                }
            }
            @Override
            public void onRemove(int etage, Piece p, Mouvement[] rot, Coordonnees coords){
                if(tourj1 && !finij1){
                    etageActuelj1 = etage;
                    recupererPiece(p, piecesJ1);
                    synchroPiece();
                    SwingUtilities.invokeLater(() -> changerJoueur());
                }
            }
            @Override
            public void run(){
                if(tourj1 && !finij1 && niveauj1.getEstFini()){
                    finij1 = true;
                    tempsFinj1 = System.currentTimeMillis();
                    tempsj1 = (int) ((tempsFinj1-tempsDebutj1)/1000);
                }
            }
        });

        niveauj2.addListener(new LevelPlacementListener() {
            @Override
            public void onPlace(int etage, Piece p, Mouvement[] rot, Coordonnees coords){
                if(!tourj1 && !finij2){
                    etageActuelj2 = etage;
                    utiliserPiece(p, piecesJ2);
                    synchroPiece();
                    SwingUtilities.invokeLater(() -> changerJoueur());
                }
            }
            @Override
            public void onRemove(int etage, Piece p, Mouvement[] rot, Coordonnees coords){
                if(!tourj1 && !finij2){
                    etageActuelj2 = etage;
                    recupererPiece(p, piecesJ2);
                    synchroPiece();
                    SwingUtilities.invokeLater(() -> changerJoueur());
                }
            }
            @Override
            public void run(){
                if(!tourj1 && !finij2 && niveauj2.getEstFini()){
                    finij2 = true;
                    tempsFinj2 = System.currentTimeMillis();
                    tempsj2 = (int) ((tempsFinj2-tempsDebutj2)/1000);
                }
            }
        });
    }

    /**
     * S'occupe de changer les tours de joueurs lors de la partie
     */
    private void changerJoueur(){
        tourj1 = !tourj1;
        synchroPiece();
        if((tourj1 && finij1)||(!tourj1 && finij2)){
            if(finij1 && finij2){
                afficherFin();
                return;
            }
            tourj1 = !tourj1;
        }
        Level nouveauNiveau = tourj1 ? niveauj1 : niveauj2;
        int etage = tourj1 ? etageActuelj1 : etageActuelj2;
        nouveauNiveau.changerEtage(etage);
        if(!tourj1){
            if(tempsDebutj2==0){
                tempsDebutj2 = System.currentTimeMillis();
            }
        }
        afficherPlateauActuel();
    }

    /**
     * Affiche le plateau du joueur qui doit jouer
     */
    private void afficherPlateauActuel(){
        JPanel panel = jeu.getView().getCardPanel();
        Level niveauActuel = tourj1 ? niveauj1 : niveauj2;
        int etageActuel = niveauActuel.getEtageActuelNum();
        if(tourj1){
            etageActuelj1 = etageActuel;
        }else{
            etageActuelj2 = etageActuel;
        }
        Etage etage = niveauActuel.getEtageActuel();
        plateau.Plateau plateau = etage.getPlateau();
        plateau.PlateauControl control = new PlateauControl(heightEcran, heightEcran, plateau, niveauActuel, jeu.getStyle());
        plateau.setPlateauControl(control);
        plateauViewActuel = new PlateauView(heightEcran, heightEcran, plateau, plateau.getPlateauControl(), jeu.getStyle());
        plateau.setPlateauView(plateauViewActuel);
        plateau.getPlateauControl().setPlateauView(plateauViewActuel);
        JPanel joueurPanel = new JPanel(new BorderLayout());
        joueurPanel.add(plateauViewActuel, BorderLayout.CENTER);
        joueur.setText("Joueur "+(tourj1 ? "1" : "2"));
        joueurPanel.add(joueur, BorderLayout.NORTH);
        String card = "PLATEAU";
        panel.add(joueurPanel, card);
        panel.revalidate();
        panel.repaint();
        ((CardLayout)panel.getLayout()).show(panel, card);
        jeu.setNiveauCourant(niveauActuel);
    }
    
    /**
     * Initialise les pièces que le joueur a en début de partie
     */
    private void initPiecesJoueur(){
        for(Map.Entry<Piece, Integer> entry : niveau.getNbrPieces().entrySet()){
            piecesJ1.put(entry.getKey(), entry.getValue());
            piecesJ2.put(entry.getKey(), entry.getValue());
        }
        synchroPiece();
    }

    /**
     * Utilise la pièce que le joueur place
     * @param piece La pièce à utiliser
     * @param total La quantité total qu'a le joueur pour cette pièce
     */
    private void utiliserPiece(Piece piece, Map<Piece, Integer> total){
        int quantite = total.getOrDefault(piece, 1);
        if(quantite>0){
            total.put(piece, quantite-1);
        }
    }

    /**
     * Récupére la pièce que le joueur retire
     * @param piece La pièce à récupérer
     * @param total La quantité total qu'a le joueur pour cette pièce
     */
    private void recupererPiece(Piece piece, Map<Piece, Integer> total){
        int quantite = total.getOrDefault(piece, 0);
        total.put(piece, quantite+1);
    }

    /**
     * Synchronise les pièces du joueur entre le niveau et lui, recharge les boutons pour
     * les quantités des pièces
     */
    private void synchroPiece(){
        Level niveauActuel = tourj1 ? niveauj1 : niveauj2;
        Map<Piece, Integer> piece = tourj1 ? piecesJ1 : piecesJ2;
        for(Map.Entry<Piece, Integer> entry : piece.entrySet()){
            niveauActuel.getNbrPieces().put(entry.getKey(), entry.getValue());
        }
        plateau.Plateau plateau = niveauActuel.getEtageActuel().getPlateau();
        plateau.PlateauControl control = plateau.getPlateauControl();
        if(control!=null){
            control.creationButtonPiece();
        }
    }

    /**
     * Affiche la fin particulière pour le mode multijoueur
     */
    private void afficherFin(){
        JPanel ecranFinPanel = new JPanel();
        ecranFinPanel.setLayout(new FlowLayout(FlowLayout.CENTER));

        String joueur;
        String couleur;
        if(tempsj1<tempsj2){
            joueur = "Joueur 1";
            couleur = "color:green";
        } else if(tempsj2<tempsj1){
            joueur = "Joueur 2";
            couleur = "color:green";
        }else{
            joueur = "Egalité";
            couleur = "color:blue";
        }

        ImageIcon victoireText = new ImageIcon(jeu.getStyle().getPathToFile("victoireText.png"));
        JLabel victoire = new JLabel(victoireText);
        JLabel stats = new JLabel(
                             "<html><p style='width:965px;font-size:60px;text-align:center;color:yellow; '>" +
                             "GAGNANT : "+joueur+"</p>" +
                             "<p style='width:965px;font-size:30px;text-align:center;color:white;'>" +
                             "Temps Joueur 1 : " + Utilitaires.formatMinSec(tempsj1) + "</p>" +
                             "<p style='width:965px;font-size:30px;text-align:center;color:white;'>" +
                             "Temps Joueur 2 : " + Utilitaires.formatMinSec(tempsj2) + "</p></html>"
                            );
        stats.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
    
        ecranFinPanel.add(victoire);
        ecranFinPanel.add(stats);        
        PanelBackground ecranFinBackground = new PanelBackground(ecranFinPanel, jeu.getStyle(), "ecranFin.png", heightEcran, heightEcran);     
        
        jeu.getView().getCardPanel().add(ecranFinBackground, "FIN_MULTIJOUEUR");
        jeu.getView().getCardPanel().revalidate();
        jeu.getView().getCardPanel().repaint();
        ((CardLayout)jeu.getView().getCardPanel().getLayout()).show(jeu.getView().getCardPanel(), "FIN_MULTIJOUEUR");
        jeu.getControl().finMultijoueur();
    }
}
