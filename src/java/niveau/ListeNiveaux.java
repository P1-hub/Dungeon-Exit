package niveau;

import aides.Aide;
import lancement.JeuModel;
import plateau.Plateau;
import plateau.PlateauControl;
import plateau.PlateauView;
import sauvegarde.SaveData;
import utilitaire.Utilitaires;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

public class ListeNiveaux extends JPanel {
    private final JeuModel jeu;
    private int heightEcran;

    /**
     * Crée une liste de niveaux
     * @param model Le modèle du jeu principal
     */
    public ListeNiveaux(JeuModel model) {
        jeu = model;
        heightEcran = Toolkit.getDefaultToolkit().getScreenSize().height;
        setSize(new Dimension((heightEcran/8)*7,heightEcran/2));
        setPreferredSize(new Dimension((heightEcran/8)*7,heightEcran/2));
        setLayout(new GridLayout(4,1,0,0));

        update();
    }

    /**
     * S'occupe du contrôle des boutons d'accès aux niveaux
     * @throws IllegalStateException Si aucun niveau n'a été chargé
     */
    private void chargementNiveaux() {
        List<Level> niveauxNormaux = SystemeNiveau.safeChargementNiveaux(TypeDeNiveau.NORMAL);
        List<Level> niveauxDefis = SystemeNiveau.safeChargementNiveaux(TypeDeNiveau.DEFI);
        List<Level> niveauxMulti = SystemeNiveau.safeChargementNiveaux(TypeDeNiveau.MULTIJOUEUR);

        if (niveauxNormaux.isEmpty() && niveauxDefis.isEmpty() && niveauxMulti.isEmpty()) {
            JLabel label = new JLabel("Pas de niveau");
            label.setHorizontalAlignment(JLabel.CENTER);
            add(label);
            return;
        }
        
        if(!niveauxNormaux.isEmpty()){
            add(createMenuRow("Niveau", niveauxNormaux));
        }
        if(!niveauxDefis.isEmpty()){
            add(createMenuRow("Defi", niveauxDefis));
        }
        if(!niveauxMulti.isEmpty()){
            add(createMenuRow("Duel", niveauxMulti));
        }
        add(createMenuRow("Special", null));
        revalidate();
        repaint();
    }

    private JPanel createMenuRow(String label, List<Level> listButton) {
        JPanel rowPanel = new JPanel(new BorderLayout());

        // Label à gauche
        JLabel rowLabel = new JLabel(label);
        rowLabel.setOpaque(false);
        rowLabel.setBackground(new Color(211,211,211,128));
        rowLabel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        rowLabel.setPreferredSize(new Dimension(100, 100));
        rowPanel.add(rowLabel, BorderLayout.WEST);

        // Ligne verticale après le label
        JSeparator verticalSep = new JSeparator(JSeparator.VERTICAL);
        rowPanel.add(verticalSep, BorderLayout.CENTER);

        // Panneau pour les boutons à droite
        JPanel buttonsPanel = new JPanel(new GridLayout(2,4,10,10));
        buttonsPanel.setBackground(new Color(211,211,211,128));

        if(listButton==null){
            buttonsPanel.add(getButton(null));
        }
        else{
            for(Level niveau : listButton) {
                JButton niveauButton = getButton(niveau);
                buttonsPanel.add(niveauButton);
            }
        }

        rowPanel.add(buttonsPanel, BorderLayout.CENTER);

        // Ajout d'une ligne horizontale en bas
        JSeparator horizontalSep = new JSeparator(JSeparator.HORIZONTAL);
        rowPanel.add(horizontalSep, BorderLayout.SOUTH);

        return rowPanel;
    }

    /**
     * Renvoie un nouveau bouton contenant le niveau à charger
     * @param niveau Le niveau pour lequel créer un bouton
     * @return Le bouton avec le niveau à charger
     */
    private JButton getButton(Level niveau) {
        if(niveau==null){
            JButton niveauAleatoireButton = new JButton("Aléatoire");
            niveauAleatoireButton.addActionListener(new NiveauControl(1000));
            return niveauAleatoireButton;
        }
        else{
            JButton niveauButton = new JButton(niveau.getNom());

            SaveData save = jeu.getSave();
            SaveData.RecordNiveau recordNiveau = save.getRecord(niveau.getType(), niveau.getNum());
            if (recordNiveau != null) {
                niveauButton.setBackground(new Color(0, 128,0, 255));

                String time = Utilitaires.formatMinSec(recordNiveau.secondes);
                int nbPieces = recordNiveau.piecesUtilises;
                int tours = recordNiveau.nbMouvements;
                niveauButton.setToolTipText("<html><p>Records:</p><p>Temps: " + time + "</p><p>Nombre de pièces: " + nbPieces + "</p><p>Nombre de tours: " + tours + "</p></html>");
            }

            niveauButton.addActionListener(new NiveauControl(niveau.getNum()));
            return niveauButton;
        }
    }

    /**
     * Met à jour le panel
     */
    public void update() {
        removeAll();
        chargementNiveaux();
        revalidate();
        repaint();
    }


    public class NiveauControl implements LevelPlacementListener, ActionListener {
        private final int num;

        public NiveauControl(int num) {
            this.num = num;
        }

        @Override
        public void run() {
            Level niveau = jeu.getNiveauCourant();
            if (niveau == null || !niveau.getEstFini()) return;
            jeu.getControl().finNiveau();
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            String buttonType = ((JButton) e.getSource()).getText();
            TypeDeNiveau typeDeNiveau = TypeDeNiveau.NORMAL;
            for(TypeDeNiveau type : TypeDeNiveau.values()){
                if(buttonType.contains(type.nomNiveau)){
                    typeDeNiveau = type;
                }
            }

            if (jeu.getNiveauCourant() != null) jeu.getNiveauCourant().unregister();

            SystemeNiveau systemeNiveau = new SystemeNiveau();
            Level niveauCharge = systemeNiveau.lecture(num, typeDeNiveau);
            assert niveauCharge != null;
            niveauCharge.addListener(this);

            if(typeDeNiveau==TypeDeNiveau.MULTIJOUEUR){
                multijoueur(niveauCharge);
            }else{
                normal(niveauCharge);
            }
        }

        /**
         * Permet l'initialisation des niveaux normaux et défis
         * @param niveauCharge Le niveau à charger
         */
        private void normal(Level niveauCharge){
            Plateau plateauEtage = niveauCharge.getEtageActuel().getPlateau();
            PlateauControl plateauControl = new PlateauControl(heightEcran, heightEcran, plateauEtage, niveauCharge, jeu.getStyle());
            PlateauView plateauView = new PlateauView(heightEcran, heightEcran, plateauEtage, plateauControl, jeu.getStyle());
            plateauControl.setPlateauView(plateauView);
            plateauEtage.setPlateauControl(plateauControl);
            plateauEtage.setPlateauView(plateauView);
            jeu.setNiveauCourant(niveauCharge);
            Plateau plateau = niveauCharge.getEtageActuel().getPlateau();
            jeu.startChrono();
            jeu.setPlateau(plateau);
            Aide aide = niveauCharge.getAide();
            jeu.getView().addPanel(aide.getView(), "AIDE");
            jeu.getView().affichageNiveau(plateauView);
            jeu.getView().showCard("PLATEAU");
        }

        /**
         * Permet l'initialisation des niveaux multijoueur
         * @param niveauCharge Le niveau à charger
         */
        private void multijoueur(Level niveauCharge){
            new Multijoueur(niveauCharge, jeu);
        }
    }
}
