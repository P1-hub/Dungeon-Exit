package EditeurDeNiveau;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

import lancement.JeuView;
import pieces.Piece;

import java.awt.CardLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

public class EditeurNiveauView {
    private JButton nextEscalierButton;
    private JButton nextButton;
    private JButton validerButton;
    private JPanel editeurPanel;
    private JComboBox<String> ObjectifComboBox;
    private JTextField etageField;
    private JTextField taillePlateauField;
    private JTextField xField;
    private JTextField yField;
    private JTextField escalierXField;
    private JTextField escalierYField;
    private JTextField etageCibleField;
    private JLabel etageEscLabel;
    private JButton nextPieceButton;
    private JButton pieceTermine;
    private JComboBox<String> pieceComboBox;
    private JTextField nombrePieceField;
    private JLabel totalPieceLabel;
    private JTextField totalPieceField;
    private JButton totalPieceValiderButton;

    private JeuView jeuView;
    private EditeurNiveauControl control;

    /**
     * Constructeur de la classe EditeurNiveauView
     * @param control Le contrôleur de l'éditeur de niveau
     * @param ComboBox La combobox des objectifs
     */
    public EditeurNiveauView(EditeurNiveauControl control, JComboBox<String> ComboBox, JComboBox<String> pieceComboBox) {
        this.control = control;
        this.ObjectifComboBox = ComboBox;
        this.pieceComboBox = pieceComboBox;
        init();
    }

    /**
     * Initialise les composants de l'éditeur de niveau
     */
    public void init(){
        nextEscalierButton = new JButton("Suivant");
        nextButton = new JButton("Suivant");
        validerButton = new JButton("Valider");
        editeurPanel = new JPanel(new CardLayout());
    }

    /**
     * Initialise le panel de l'éditeur de niveau
     */
    public void editeurPanel(){
        
        nextPieceButton = new JButton("Suivant");
        pieceTermine = new JButton("Terminer");
        totalPieceValiderButton = new JButton("Valider");
        nextEscalierButton = new JButton("Suivant");
        nextButton = new JButton("Suivant");
        validerButton = new JButton("Valider");
        editeurPanel = new JPanel(new CardLayout());

        formEtages();
        formObjectif();
        formEscalier();
        formPiece();
        formTotalPiece();
        jeuView.getCardPanel().add(editeurPanel, "EDITEUR");
    }

    /**
     * Formulaire pour définir le nombre d'étages et la taille du plateau
     */
    public void formEtages(){
        JPanel formulairePanel = new JPanel(new GridBagLayout());
        formulairePanel.setBorder(BorderFactory.createTitledBorder("Définir le nombre d'étages"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
    
        JLabel etageLabel = new JLabel("Nombre d'étages:");
        etageLabel.setFont(new Font("Arial", Font.BOLD, 14));
        gbc.gridx = 0;
        gbc.gridy = 0;
        formulairePanel.add(etageLabel, gbc);
    
        etageField = new JTextField(5);
        etageField.setFont(new Font("Arial", Font.PLAIN, 14));
        gbc.gridx = 1;
        gbc.gridy = 0;
        formulairePanel.add(etageField, gbc);
    
        JLabel taillePlateauLabel = new JLabel("Taille du plateau:");
        taillePlateauLabel.setFont(new Font("Arial", Font.BOLD, 14));
        gbc.gridx = 0;
        gbc.gridy = 1;
        formulairePanel.add(taillePlateauLabel, gbc);

        taillePlateauField = new JTextField(5);
        taillePlateauField.setFont(new Font("Arial", Font.PLAIN, 14));
        gbc.gridx = 1;
        gbc.gridy = 1;
        formulairePanel.add(taillePlateauField, gbc);
        
        validerButton.setFont(new Font("Arial", Font.BOLD, 14));
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        formulairePanel.add(validerButton, gbc);
        editeurPanel.add(formulairePanel, "FORMULAIRE");
    }

    /**
     * Formulaire pour placer les objectifs
     */
    public void formObjectif(){
        JPanel objectifPanel = new JPanel(new GridBagLayout());
        objectifPanel.setBorder(BorderFactory.createTitledBorder("Placer les Objectifs"));
        GridBagConstraints gbcObj = new GridBagConstraints();
        gbcObj.insets = new Insets(10, 10, 10, 10);
        gbcObj.fill = GridBagConstraints.HORIZONTAL;
        gbcObj.gridx = 0;
        gbcObj.gridy = 0;
        objectifPanel.add(new JLabel("Type d'objectif:"), gbcObj);
        gbcObj.gridx = 1;
        objectifPanel.add(ObjectifComboBox, gbcObj);
    
        xField = new JTextField(5);
        yField = new JTextField(5);
        etageCibleField = new JTextField(5);
    
        gbcObj.gridx = 0;
        gbcObj.gridy = 1;
        objectifPanel.add(new JLabel("Étage cible:"), gbcObj);
        gbcObj.gridx = 1;
        objectifPanel.add(etageCibleField, gbcObj);
    
        gbcObj.gridx = 0;
        gbcObj.gridy = 2;
        objectifPanel.add(new JLabel("Position X (A-Z):"), gbcObj);
        gbcObj.gridx = 1;
        objectifPanel.add(xField, gbcObj);
    
        gbcObj.gridx = 0;
        gbcObj.gridy = 3;
        objectifPanel.add(new JLabel("Position Y ([1-9]+):"), gbcObj);
        gbcObj.gridx = 1;
        objectifPanel.add(yField, gbcObj);
    
        gbcObj.gridx = 0;
        gbcObj.gridy = 4;
        gbcObj.gridwidth = 2;
        objectifPanel.add(nextButton, gbcObj);
        editeurPanel.add(objectifPanel, "OBJECTIFS");
    }

    /**
     * Formulaire pour placer les escaliers
     */
    public void formEscalier(){
        JPanel escalierPanel = new JPanel(new GridBagLayout());
        escalierPanel.setBorder(BorderFactory.createTitledBorder("Placer les Escaliers"));
        GridBagConstraints gbcEsc = new GridBagConstraints();
        gbcEsc.insets = new Insets(10, 10, 10, 10);
        gbcEsc.fill = GridBagConstraints.HORIZONTAL;
    
        etageEscLabel = new JLabel("Étage: 0");
        escalierXField = new JTextField(5);
        escalierYField = new JTextField(5);

    
        gbcEsc.gridx = 0;
        gbcEsc.gridy = 0;
        gbcEsc.gridwidth = 2;
        escalierPanel.add(etageEscLabel, gbcEsc);
        gbcEsc.gridwidth = 1;
        
        gbcEsc.gridy = 1;
        escalierPanel.add(new JLabel("Position X (A-Z):"), gbcEsc);
        gbcEsc.gridx = 1;
        escalierPanel.add(escalierXField, gbcEsc);
    
        gbcEsc.gridx = 0;
        gbcEsc.gridy = 2;
        escalierPanel.add(new JLabel("Position Y ([1-9]+):"), gbcEsc);
        gbcEsc.gridx = 1;
        escalierPanel.add(escalierYField, gbcEsc);
    
        gbcEsc.gridx = 0;
        gbcEsc.gridy = 4;
        gbcEsc.gridwidth = 2;
        escalierPanel.add(nextEscalierButton, gbcEsc);
        editeurPanel.add(escalierPanel, "ESCALIERS");
    }

    /**
     * Formulaire pour les pièces que l'utilisateur souhaite ajouter
     */
    public void formPiece(){
        JPanel piecePanel = new JPanel(new GridBagLayout());
        piecePanel.setBorder(BorderFactory.createTitledBorder("Ajouter des Pièces"));
        GridBagConstraints gbcPiece = new GridBagConstraints();
        gbcPiece.insets = new Insets(10, 10, 10, 10);
        gbcPiece.fill = GridBagConstraints.HORIZONTAL;

        gbcPiece.gridx = 0;
        gbcPiece.gridy = 0;
        piecePanel.add(new JLabel("Type de pièce:"), gbcPiece);
        gbcPiece.gridx = 1;
        piecePanel.add(pieceComboBox, gbcPiece);

        nombrePieceField = new JTextField(5);
        gbcPiece.gridx = 0;
        gbcPiece.gridy = 1;
        piecePanel.add(new JLabel("Nombre:"), gbcPiece);
        gbcPiece.gridx = 1;
        piecePanel.add(nombrePieceField, gbcPiece);

        gbcPiece.gridx = 0;
        gbcPiece.gridy = 2;
        gbcPiece.gridwidth = 2;
        piecePanel.add(nextPieceButton, gbcPiece);
        gbcPiece.gridy = 3;
        piecePanel.add(pieceTermine, gbcPiece);

        editeurPanel.add(piecePanel, "PIECES");
    }

    /**
     * Formulaire pour le total des pièces autorisées
     */
    public void formTotalPiece(){
        JPanel totalPiecePanel = new JPanel(new GridBagLayout());
        totalPiecePanel.setBorder(BorderFactory.createTitledBorder("Total des pièces"));
        GridBagConstraints gbcTotalPiece = new GridBagConstraints();
        gbcTotalPiece.insets = new Insets(10, 10, 10, 10);
        gbcTotalPiece.fill = GridBagConstraints.HORIZONTAL;

        totalPieceLabel = new JLabel("Total des pièces:");
        totalPieceLabel.setFont(new Font("Arial", Font.BOLD, 14));
        gbcTotalPiece.gridx = 0;
        gbcTotalPiece.gridy = 0;
        totalPiecePanel.add(totalPieceLabel, gbcTotalPiece);

        totalPieceField = new JTextField(5);
        totalPieceField.setFont(new Font("Arial", Font.PLAIN, 14));
        gbcTotalPiece.gridx = 1;
        totalPiecePanel.add(totalPieceField, gbcTotalPiece);

        totalPieceValiderButton.setFont(new Font("Arial", Font.BOLD, 14));
        gbcTotalPiece.gridx = 0;
        gbcTotalPiece.gridy = 1;
        gbcTotalPiece.gridwidth = 2;
        totalPiecePanel.add(totalPieceValiderButton, gbcTotalPiece);

        editeurPanel.add(totalPiecePanel, "TOTALPIECES");
    }


    /**
     * Affiche une boîte de dialogue d'erreur avec un message spécifié
     * @param message Le message d'erreur à afficher
     */
    public void showErrorBox(String message) {
        javax.swing.JOptionPane.showMessageDialog(
            null,
            message,
            "Erreur",
            javax.swing.JOptionPane.ERROR_MESSAGE
        );
    }

    /**
     * permet de définir la vue dans laquelle il s'affichera
     * @param jeuView La vue du jeu
     */
    public void setJeuView(JeuView jeuView) {
        this.jeuView = jeuView;
    }

    /**
     * Permet d'obtenir le bouton next de des escaliers l'éditeur de niveau
     * @return Le bouton next de des escaliers l'éditeur de niveau
     */
    public JButton getNextEscalierButton(){
        return nextEscalierButton;
    }

    /**
     * Permet d'obtenir le bouton next de l'éditeur de niveau
     * @return Le bouton next de l'éditeur de niveau
     */
    public JButton getNextButton(){
        return nextButton;
    }

    /**
     * Permet d'obtenir le bouton valider de l'éditeur de niveau
     * @return Le bouton valider de l'éditeur de niveau
     */
    public JButton getValiderButton(){
        return validerButton;
    }

    /**
     * Permet d'obtenir le panel de l'éditeur de niveau
     * @return Le panel de l'éditeur de niveau
     */
    public JPanel getEditeurPanel(){
        return editeurPanel;
    }

    /**
     * Permet d'obtenir la combobox de l'éditeur de niveau
     * @return La combobox de l'éditeur de niveau
     */
    public JComboBox<String> getObjectifComboBox(){
        return ObjectifComboBox;
    }

    public JComboBox<String> getPieceComboBox(){
        return pieceComboBox;
    }

    public JTextField getPieceField(){
        return nombrePieceField;
    }

    /**
     * Permet d'obtenir le champ de texte pour l'étage de l'éditeur de niveau
     * @return Le champ de texte pour l'étage de l'éditeur de niveau
     */
    public JTextField getEtageField(){
        return etageField;
    }

    /**
     * Permet d'obtenir le champ de texte pour la taille du plateau de l'éditeur de niveau
     * @return Le champ de texte pour la taille du plateau de l'éditeur de niveau
     */
    public JTextField getTaillePlateauField(){
        return taillePlateauField;
    }

    /**
     * Permet d'obtenir le champ de texte pour la position X de l'éditeur de niveau
     * @return Le champ de texte pour la position X de l'éditeur de niveau
     */
    public JTextField getXField(){
        return xField;
    }

    /**
     * Permet d'obtenir le champ de texte pour la position Y de l'éditeur de niveau
     * @return Le champ de texte pour la position Y de l'éditeur de niveau
     */
    public JTextField getYField(){
        return yField;
    }

    /**
     * Permet d'obtenir le champ de texte pour la position X de l'escalier de l'éditeur de niveau
     * @return Le champ de texte pour la position X de l'escalier de l'éditeur de niveau
     */
    public JTextField getEscalierXField(){
        return escalierXField;
    }

    /**
     * Permet d'obtenir le champ de texte pour la position Y de l'escalier de l'éditeur de niveau
     * @return Le champ de texte pour la position Y de l'escalier de l'éditeur de niveau
     */
    public JTextField getEscalierYField(){
        return escalierYField;
    }

    /**
     * Permet d'obtenir le champ de texte pour l'étage cible de l'éditeur de niveau
     * @return Le champ de texte pour l'étage cible de l'éditeur de niveau
     */
    public JTextField getEtageCibleField(){
        return etageCibleField;
    }

    public JTextField getTotalPieceField(){
        return totalPieceField;
    }

    /**
     * Permet d'obtenir le label de l'étage pour l'escalier de l'éditeur de niveau
     * @return Le label de l'étage pour l'escalier de l'éditeur de niveau
     */
    public JLabel getEtageEscLabel(){
        return etageEscLabel;
    }

    /**
     * Permet de charger le cardlayout de l'éditeur de niveau
     */
    public void showCardEditeur(String cardName){
        CardLayout cl = (CardLayout) editeurPanel.getLayout();
        cl.show(editeurPanel, cardName);
    }

    /**
     * Permet d'obtenir le bouton next du formulaire pièce de l'éditeur de niveau
     * @return Le bouton next next du formulaire pièce de l'éditeur de niveau
     */
    public JButton getNextPieceButton(){
        return nextPieceButton;
    }

    /**
     * Permet d'obtenir le bouton terminer du formulaire pièce de l'éditeur de niveau
     * @return Le bouton terminer du formulaire pièce de l'éditeur de niveau
     */
    public JButton getPieceTermine(){
        return pieceTermine;
    }

    /**
     * Permet d'obtenir le bouton valider du formulaire total pièce de l'éditeur de niveau
     * @return Le bouton valider du formulaire total pièce de l'éditeur de niveau
     */
    public JButton getTotalPieceValiderButton(){
        return totalPieceValiderButton;
    }

    /**
     * Permet de configurer la combobox du formulaire Piece de l'éditeur de niveau
     * @param pieceComboBox La combobox du formulaire Piece de l'éditeur de niveau
     */
    public void setComboBoxPiece(JComboBox<String> pieceComboBox){
        this.pieceComboBox = pieceComboBox;
        ObjectifComboBox.revalidate();
        ObjectifComboBox.repaint();
    }

    /**
     * Permet de configurer la combobox de l'éditeur de niveau
     * @param ObjectifComboBox La combobox de l'éditeur de niveau
     */
    public void setComboBox(JComboBox<String> ObjectifComboBox) {
        this.ObjectifComboBox = ObjectifComboBox;
        ObjectifComboBox.revalidate();
        ObjectifComboBox.repaint();
    }
}
