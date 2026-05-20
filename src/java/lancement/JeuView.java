package lancement;

import EditeurDeNiveau.EditeurNiveauView;
import niveau.ListeNiveaux;
import plateau.PlateauView;
import sauvegarde.SaveData;
import sound.SoundManager;
import utilitaire.ImagePanel;
import utilitaire.Utilitaires;
import view.PanelBackground;
import view.ReglesView;
import view.Style;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.IOException;

public class JeuView extends JFrame {
    private final JeuModel model;

    private JPanel cardPanel;
    private CardLayout cardlayout;
    private JPanel panel;
    private PlateauView plateauPanel;
    private JPanel parametresPanel;
    private JPanel niveauxPanels;
    private JButton niveauxButton, reglesButton, plateauButton, editeurButton, parametresButton, aideButton;
    private EditeurNiveauView editeurNiveauView;
    private ListeNiveaux niveaux;
    private int heightEcran;


    /**
     * Crée la partie visuel du cardlayout
     */
    public JeuView(JeuModel model) {
        this.model = model;
        setTitle("A Dungeon exit");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        heightEcran = Toolkit.getDefaultToolkit().getScreenSize().height;
        setSize(heightEcran,heightEcran);
        setResizable(false);
        setLocationRelativeTo(null);
        init();
    }
    
    /**
     * Initialise la partie visuel(Panel ayant les boutons, les boutons et le cardlayout)
     */
    private void init() {
        panel = new JPanel();
        panel.setSize(heightEcran,heightEcran);
        niveauxButton = new JButton("Niveaux");
        reglesButton = new JButton("Règles");
        plateauButton = new JButton("Plateau");
        parametresButton = new JButton("Paramètres");
        editeurButton = new JButton("Editeur");
        aideButton = new JButton("Aide");
        panel.add(niveauxButton);
        panel.add(reglesButton);
        panel.add(plateauButton);
        panel.add(parametresButton);
        panel.add(editeurButton);
        panel.add(aideButton);
        panel.setBackground(new Color(192,192,192));
        cardlayout = new CardLayout();
        cardPanel = new JPanel(cardlayout);
        
        setLayout(new BorderLayout());
        add(panel, BorderLayout.NORTH);
        add(cardPanel, BorderLayout.CENTER);

        try {
            niveaux = new ListeNiveaux(model);
            JPanel mainmenu = new JPanel(new GridBagLayout());
            mainmenu.setSize(heightEcran,heightEcran);

            mainmenu.add(niveaux);

            PanelBackground menuBackground = new PanelBackground(mainmenu, model.getStyle(), "background_menu.png",heightEcran,heightEcran);
            ImagePanel title = new ImagePanel(model.getStyle().getPathToFile("titre.png"));
            title.setBounds(heightEcran/4,0,heightEcran/2,heightEcran/4);
            title.setOpaque(false);
            menuBackground.add(title, Integer.valueOf(2));
            cardPanel.add(menuBackground, "NIVEAUX");

            ReglesView regles = new ReglesView();
            cardPanel.add(regles.getScrollPane(), "REGLES");
        } catch (IOException e) {
            System.err.println("Echec du chargement des cartes:\n" + e);
        }
    }

    /**
     * Permet de selectionner un niveau a jouer
     * @param plateauPanel Le plateau à afficher
     */
    public void affichageNiveau(PlateauView plateauPanel) {
        cardPanel.add(plateauPanel, "PLATEAU");
        plateauPanel.revalidate();
        plateauPanel.repaint();
    }

    public void addPanel(JPanel panel, String card) { cardPanel.add(panel, card); }

    public void updateNiveaux() {
        niveaux.update();
    }

    /**
     * Charge l'écran de fin de niveau
     * @param tempsFinal Le temps en secondes que le joueur a pris à finir le niveau
     * @param aidesUtilisees Le nombre d'aides que le joueur a demandé
     * @param piecesUtilises Le nombre de pièces utilisé par le joueur
     * @param tours Le nombre de tours pour finir le niveau
     * @param prev L'ancien record du niveau
     */
    public void afficherEcranFin(int tempsFinal, int aidesUtilisees, int piecesUtilises, int tours, SaveData.RecordNiveau prev) {
        JPanel ecranFinPanel = new JPanel();
        ecranFinPanel.setLayout(new FlowLayout(FlowLayout.CENTER));
        String temps = Utilitaires.formatMinSec(tempsFinal);

        String record = " <b style='color:yellow'>(Nouveau Record!)</b>";
        boolean recordTemps = false, recordPieces = false, recordTours = false;
        if (prev != null) {
            recordTemps = tempsFinal < prev.secondes;
            recordPieces = piecesUtilises < prev.piecesUtilises;
            recordTours = tours < prev.nbMouvements;
        }
    
        ImageIcon victoireText = new ImageIcon(model.getStyle().getPathToFile("victoireText.png"));
        JLabel victoire = new JLabel(victoireText);
        JLabel stats = new JLabel(
                "<html><p style='width:965px;font-size:30px;text-align:center;color:white;'>"
                +"Temps final: "+ temps + ((recordTemps) ? record : "")+"</p><p style='width:965px;font-size:30px;text-align:center;color:white;'>"
                +"Aides utilisées: " + aidesUtilisees +"</p><p style='width:965px;font-size:30px;text-align:center;color:white;'>"
                +"Pièces utilisées: " +piecesUtilises+ ((recordPieces) ? record : "")+"</p><p style='width:965px;font-size:30px;text-align:center;color:white;'>"
                +"Nombre de tours: " + tours + ((recordTours) ? record : "")+ "</p></html>"
        );
        stats.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
    
        ecranFinPanel.add(victoire);
        ecranFinPanel.add(stats);   
        PanelBackground ecranFinBackground = new PanelBackground(ecranFinPanel, model.getStyle(), "ecranFin.png", heightEcran, heightEcran);     
        
        cardPanel.add(ecranFinBackground, "FIN_NIVEAU");
        cardPanel.revalidate();
        cardPanel.repaint();

        Utilitaires.runLater(500, () -> cardlayout.show(cardPanel, "FIN_NIVEAU"));
    }

    /**
     * Charge l'écran de paramètres
     * @param soundManager L'instance de sound manager qui sera utilisée
     */
    public void creationParametresPanel(SoundManager soundManager) {
        JPanel parametresPanel = new JPanel();
        parametresPanel.setLayout(new BoxLayout(parametresPanel, BoxLayout.Y_AXIS));

        JPanel volumePanel = new JPanel();
        volumePanel.setLayout(new FlowLayout(FlowLayout.CENTER));
        
        JLabel volumeLabel = new JLabel("Volume");
        volumeLabel.setFont(new Font("Times New Roman", Font.BOLD, 50));
        volumeLabel.setForeground(Color.WHITE);
        JSlider volumeSlider = new JSlider(0, 100, (int) (model.getVolume() * 100.0));
        volumeSlider.setMajorTickSpacing(25);
        volumeSlider.setMinorTickSpacing(5);
        volumeSlider.setPaintTicks(true);
        volumeSlider.setPaintLabels(true);
        volumeSlider.setPreferredSize(new Dimension((heightEcran/16)*15, heightEcran/16));

        volumeSlider.addChangeListener(e -> {
            int volumeValue = volumeSlider.getValue();
            model.setVolume(volumeValue / 100.0);
        });

        volumeLabel.setOpaque(false);
        volumeSlider.setOpaque(false);
        volumePanel.add(volumeLabel);
        volumePanel.add(volumeSlider);

        JPanel themePanel = new JPanel();
        themePanel.setLayout(new FlowLayout(FlowLayout.CENTER));

        JLabel themeLabel = new JLabel("Choisir le thème");
        themeLabel.setFont(new Font("Times New Roman", Font.BOLD, 50));
        themeLabel.setForeground(Color.WHITE);
        JComboBox<Style> themeComboBox = new JComboBox<>(Style.values());
        themeComboBox.setPreferredSize(new Dimension((heightEcran/16)*15, heightEcran/16));
        themeComboBox.setSelectedItem(model.getStyle());

        themeComboBox.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED) {
                Style selected = (Style) themeComboBox.getSelectedItem();
                if (selected == null || model.getStyle() == selected) return;

                model.setStyle(selected);
                model.getControl().playBgmMusic();
            }
        });

        themeLabel.setOpaque(false);
        themeComboBox.setOpaque(false);
        themePanel.add(themeLabel);
        themePanel.add(themeComboBox);

        volumePanel.setOpaque(false);
        themePanel.setOpaque(false);
        parametresPanel.add(volumePanel);
        parametresPanel.add(themePanel);

        PanelBackground menuBackground = new PanelBackground(parametresPanel, model.getStyle(), "background_menu_flou_V2.png",heightEcran,heightEcran);
        cardPanel.add(menuBackground, "PARAMETRES");
    }


    /**
     * Affiche la carte dont le nom est spécifié
     * @param cardName Carte à afficher
     */
    public void showCard(String cardName){
        cardlayout.show(cardPanel, cardName);
    }

    /**
     * Permet d'obtenir le panel de niveaux
     * @return Le panel de niveaux
     */
    public JPanel getNiveauxPanel(){
        return (JPanel) cardPanel.getComponent(0);
    }

    /**
     * Permet d'obtenir le bouton de la carte "niveaux" du cardlayout
     * @return Le bouton de la carte "niveaux"
     */
    public JButton getNiveauxButton(){
        return niveauxButton;
    }

     /**
     * Permet d'obtenir le bouton de la carte "règles" du cardlayout
     * @return Le bouton de la carte "règles"
     */
    public JButton getReglesButton(){
        return reglesButton;
    }

    /**
     * Permet d'obtenir le bouton de la carte "plateau" du cardlayout
     * @return Le bouton de la carte "plateau"
     */
    public JButton getPlateauButton(){
        return plateauButton;
    }

    /**
     * Permet d'obtenir le bouton de la carte "paramètres" du cardlayout
     * @return Le bouton de la carte "paramètres"
     */
    public JButton getParametresButton(){
        return parametresButton;
    }

    /**
     * Permet d'obtenir le bouton de la carte "éditeur" du cardlayout
     * @return Le bouton de la carte "éditeur"
     */
    public JButton getEditeurButton(){
        return editeurButton;
    }

    /**
     * Permet d'obtenir le bouton de la carte "aide" du cardlayout
     * @return Le bouton de la carte "aide"
     */
    public JButton getAideButton(){
        return aideButton;
    }

    /**
     * Permet d'obtenir le panel
     * @return Le panel
     */
    public JPanel getCardPanel() {
        return cardPanel;
    }
}
