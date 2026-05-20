package plateau;

import cases.Case;
import cases.EscalierAction;
import cases.ObjectifType;
import pieces.Piece;
import utilitaire.Coordonnees;
import utilitaire.ImagePanel;
import utilitaire.Mouvement;
import view.Style;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;

public class PlateauView extends JPanel implements PlacementListener {
    private int height, width;
    private JPanel plateau = new JPanel();
    private Plateau pl;
    private final PlateauControl plControl;
    private JLayeredPane panelDroite;
    private JPanel panelGauche;
    private JPanel panelHaut;
    private JLayeredPane panelBas;
    private JLabel labelGauche;
    private JLabel labelHaut;
    private ImagePanel backgroundPanel;
    private ImagePanel backgroundPanelDroite;
    private JPanel buttonPiece;
    private JPanel buttonMouvement;
    private final Style style;
    private JPanel overlay = new JPanel();
    private JLayeredPane layeredPane;
    
    /**
     * Permet l'initialisation graphique d'un plateau de jeu sous forme JPanel
     * @param width La largeur de la fenêtre
     * @param height La hauteur de la fenêtre
     * @param pl Le plateau à charger
     */
    public PlateauView(int width, int height, Plateau pl, PlateauControl plateauControl, Style style){
        this.height = height;
        this.width = width;
        this.style = style;
        this.plControl = plateauControl;

        setLayout(new BorderLayout(0,0));
        creationBordure();
        setPlateau(pl);

        this.add(plateau,BorderLayout.CENTER);

        

        this.addComponentListener(new ComponentAdapter() {
            public void componentResized(ComponentEvent e){
                updateTaille();
            }
        });

        layeredPane = new JLayeredPane();
        layeredPane.setLayout(null);
        layeredPane.setPreferredSize(new Dimension(width, height));

        plateau = chargementPlateauButton();
        plateau.setLayout(new GridLayout(pl.getTaille(), pl.getTaille()));
        plateau.setBounds(0, 0, (width/3)*2, (height/3)*2);

        overlay = new JPanel(null); 
        overlay.setOpaque(false);
        overlay.setBounds(0, 0, (width/3)*2, (height/3)*2);

        layeredPane.add(plateau, Integer.valueOf(0));
        layeredPane.add(overlay, Integer.valueOf(1));

        this.add(layeredPane, BorderLayout.CENTER);

    }

    /**
     * Permet l'affichage des images sur le bord du plateau
     */
    private void creationBordure(){
        panelDroite = new JLayeredPane();
        panelDroite.setPreferredSize(new Dimension(width/6,(height/3)*2));
        backgroundPanelDroite = new ImagePanel(style.getPathToFile("bordure_droite.png"));
        backgroundPanelDroite.setBounds(0, 0, width/6,(height/3)*2);
        panelDroite.add(backgroundPanelDroite, Integer.valueOf(0));
        buttonMouvement = plControl.getButtonMouvement();
        buttonMouvement.setBounds(0, width/4, width/6,(height/3)*2);
        buttonMouvement.setOpaque(false);
        panelDroite.add(buttonMouvement,Integer.valueOf(1));

        panelGauche = new JPanel(new BorderLayout());
        panelGauche.setPreferredSize(new Dimension(width/6,(height/3)*2));
        ImageIcon imageIconGauche = new ImageIcon(style.getPathToFile("bordure_gauche.png"));
        labelGauche = new JLabel(imageIconGauche);
        labelGauche.setHorizontalAlignment(JLabel.CENTER);
        panelGauche.add(labelGauche, BorderLayout.CENTER);

        panelHaut = new JPanel(new BorderLayout());
        panelHaut.setPreferredSize(new Dimension(width,height/6));
        ImageIcon imageIconHaut = new ImageIcon(style.getPathToFile("bordure_haut.png"));
        labelHaut = new JLabel(imageIconHaut);
        labelHaut.setHorizontalAlignment(JLabel.CENTER);
        panelHaut.add(labelHaut, BorderLayout.CENTER);

        panelBas = new JLayeredPane();
        panelBas.setPreferredSize(new Dimension(width,height/6));
        backgroundPanel = new ImagePanel(style.getPathToFile("bordure_bas.png"));
        backgroundPanel.setBounds(0, 0, width, height/6);
        panelBas.add(backgroundPanel, Integer.valueOf(0));
        buttonPiece = plControl.getButtonPiece();
        buttonPiece.setBounds(0, 70, (width/3)*2, height/6);
        buttonPiece.setOpaque(false);
        panelBas.add(buttonPiece,Integer.valueOf(1));

        this.add(panelGauche,BorderLayout.LINE_START);
        this.add(panelDroite,BorderLayout.LINE_END);
        this.add(panelHaut,BorderLayout.PAGE_START);
        this.add(panelBas,BorderLayout.PAGE_END);
    }

    /**
     * Permet le chargement, l'affichage du plateau et l'ajout des boutons
     */
    public void chargementPlateau(){
        plateau.removeAll();
    
        for (int i = 0; i < pl.getTaille() * pl.getTaille(); i++) {
            Coordonnees coord = new Coordonnees(i % pl.getTaille(), i / pl.getTaille());
            Case c = pl.getCase(coord);

            ImageIcon originalIcon = new ImageIcon(style.getPathToFile(c.getImage()));
            Image imgCase = originalIcon.getImage();
            Image resizeImageCase = imgCase.getScaledInstance(height/pl.getTaille(), height/pl.getTaille(), Image.SCALE_SMOOTH);
            ImageIcon iconeCase = new ImageIcon(resizeImageCase);
            
            JButton button = new JButton(iconeCase);
            plControl.addActionListener(coord, button, c);
            plateau.add(button);
        }
    
        // Ajout des objectifs
        for(ObjectifType o : ObjectifType.values()){
            Coordonnees coordo = pl.getLocation(o);
            if(coordo != null){
                int index = (coordo.getSecond() * pl.getTaille()) + coordo.getFirst();
                plateau.remove(index);

                ImageIcon originalIcon = new ImageIcon(style.getPathToFile(o.image));
                Image imgCase = originalIcon.getImage();
                Image resizeImageCase = imgCase.getScaledInstance(height/pl.getTaille(), height/pl.getTaille(), Image.SCALE_SMOOTH);
                ImageIcon iconeCase = new ImageIcon(resizeImageCase);

                JButton objButton = new JButton(iconeCase);
    
                if(o == ObjectifType.ESCALIER){
                    objButton.addMouseListener(new java.awt.event.MouseAdapter() {
                        @Override
                        public void mouseClicked(java.awt.event.MouseEvent e) {
                            if (SwingUtilities.isLeftMouseButton(e)) {
                                plControl.actionEscalier(coordo, EscalierAction.MONTER);
                                resetOverlay();
                            }
                            if (SwingUtilities.isRightMouseButton(e)) {
                                plControl.actionEscalier(coordo, EscalierAction.DESCENDRE);
                                resetOverlay();
                            }
                        }
                    });
                }
                plControl.addActionListener(coordo, objButton, pl.getCase(coordo));
                plateau.add(objButton, index);
            }
        }
    
        plateau.revalidate();
        plateau.repaint();
    }
    

    /**
     * Permet la mise à jour des panels lors du passage en pleine écran
     */
    private void updateTaille(){
        int newWidth = getWidth();
        int newHeight = getHeight();
        width = newWidth;
        height = newHeight;
        plateau.setPreferredSize(new Dimension((newWidth/3)*2, (newHeight/3)*2));
        panelHaut.setPreferredSize(new Dimension(newWidth, newHeight/6));
        panelBas.setPreferredSize(new Dimension(newWidth, newHeight/6));
        panelGauche.setPreferredSize(new Dimension(newWidth/6, (newHeight/3)*2));
        panelDroite.setPreferredSize(new Dimension(newWidth/6, (newHeight/3)*2));
        backgroundPanel.setBounds(0, 0, newWidth, newHeight/6);
        backgroundPanel.setSize(newWidth, newHeight/6);
        backgroundPanelDroite.setBounds(0, 0, newWidth/6,(newHeight/3)*2);
        backgroundPanelDroite.setSize(newWidth/6,(newHeight/3)*2);
        //x=la moitié de l'espace (newWidth/2) - la moitié de l'espace aloué (((newWidth/6)*5)/2)
        buttonPiece.setBounds((newWidth/2)-((newWidth/6)*5)/2, newHeight/40, (newWidth/6)*5, newHeight);
        buttonMouvement.setBounds(0, newHeight/4, newWidth/6, (newHeight/3)*2);

        layeredPane.setPreferredSize(new Dimension(newWidth, newHeight));
        plateau.setBounds(0, 0, (newWidth/3)*2, (newHeight/3)*2);
        overlay.setBounds(0, 0, (newWidth/3)*2, (newHeight/3)*2);

        updateBordure();
        revalidate();
        repaint();
        chargementPlateau();
    }

    /**
     * Permet la mise à jours des images des bordures lors du passage en pleine écran
     */
    private void updateBordure(){
        try {
            ImageIcon imageIconGauche = new ImageIcon(style.getPathToFile("bordure_gauche.png"));
            ImageIcon imageIconHaut = new ImageIcon(style.getPathToFile("bordure_haut.png"));
            Image imageGauche = imageIconGauche.getImage().getScaledInstance(width/6, (height/3)*2, Image.SCALE_SMOOTH);
            Image imageHaut = imageIconHaut.getImage().getScaledInstance(width, height/6, Image.SCALE_SMOOTH);
            labelGauche.setIcon(new ImageIcon(imageGauche));
            labelHaut.setIcon(new ImageIcon(imageHaut));
            backgroundPanel.setImage(style.getPathToFile("bordure_bas.png"));
            backgroundPanelDroite.setImage(style.getPathToFile("bordure_droite.png"));
        } catch (Exception e) {
            System.err.println(e.getMessage());
        }
    }

    public void refresh(){
        updateTaille();
        plateau.revalidate();
        plateau.repaint();
        overlay.repaint();
    }

    /**
     * Met à jour le contenu du panel
     */
    public void update() {
        chargementPlateau();
        plateau.revalidate();
        plateau.repaint();
        overlay.repaint();
    }

    /**
     * Crée le JPanel contenant les boutons et s'occupe du placement des pièces sur le plateau
     * @return La JPanel des boutons
     */
    public JPanel chargementPlateauButton() {
        JPanel plateauPanel = new JPanel();
        GridLayout layout = new GridLayout(pl.getTaille(),pl.getTaille(),0,0);
        plateauPanel.setLayout(layout);
        plateauPanel.setSize((width/3)*2, (height/3)*2);

        int nbCases = pl.getTaille() * pl.getTaille();
        for (int i = 0; i < nbCases; i++) {
            Coordonnees coord = new Coordonnees(i % pl.getTaille(), i / pl.getTaille());
            Case c = pl.getCase(coord);

            ImageIcon imgCase = new ImageIcon(style.getPathToFile(c.getImage()));
            JButton button = new JButton(imgCase);
            plControl.addActionListener(coord, button, c);
            plateauPanel.add(button);
        }
        return plateauPanel;
    }

    /**
     * Définit un nouveau plateau depuis lequel récuperer les données, et met à jour l'affichage
     * @param p Le nouveau plateau
     */
    protected void setPlateau(Plateau p) {
        if (pl != null) pl.removeListener(this);
        this.pl = p;
        p.addListener(this);
        update();
    }


    @Override
    public void onPlace(Piece p, Mouvement[] piece, Coordonnees coords) {
        update();
        refresh();
    }

    @Override
    public void onRemove(Piece p, Mouvement[] piece, Coordonnees coords) {
        update();
        refresh();
    }

    /**
     * Fait ressortir en surbrillance les cases où vont être placé la pièce
     * @param c coordonnees de la case à colorer
     */
    public void setCaseVisualise(Coordonnees c, Color color) {
        JPanel surbrillance = new JPanel();
        surbrillance.setBackground(color);
        surbrillance.setOpaque(true);

        int taille = pl.getTaille();
        int caseWidth = plateau.getWidth() / taille;
        int caseHeight = plateau.getHeight() / taille;

        surbrillance.setBounds(c.getFirst() * caseWidth, c.getSecond() * caseHeight, caseWidth, caseHeight);
        overlay.add(surbrillance);
        overlay.repaint();
    }


    public void resetOverlay() {
        overlay.removeAll();
        overlay.revalidate();
        overlay.repaint();
    }

}
