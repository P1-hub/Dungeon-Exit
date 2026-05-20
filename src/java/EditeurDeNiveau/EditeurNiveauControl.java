package EditeurDeNiveau;

import lancement.JeuModel;
import lancement.JeuView;
import niveau.TypeDeNiveau;

import javax.swing.JComboBox;
import java.util.HashMap;
import java.util.List;

public class EditeurNiveauControl {
    private EditeurNiveauView view;
    private EditeurNiveauModel model;
    private List<String> objectifsRestants;
    private JComboBox<String> objectifComboBox;
    private JComboBox<String> pieceComboBox;
    private int nbEtage;
    private int tailleDuPlateau;
    private int totalPieces;
    private HashMap<String, String> objectifsData;
    private HashMap<String, String> escaliersData;
    private HashMap<String, String> pieceDisponible;

    private JeuModel jeuModel;

    /**
     * Crée la partie contrôle de l'éditeur de niveau
     * @param jeuView la view du jeu
     * @param jeuModel le modèle du jeu
     */
    public EditeurNiveauControl(JeuView jeuView, JeuModel jeuModel){
        this.objectifsData = new HashMap<>();
        this.escaliersData = new HashMap<>();
        this.pieceDisponible = new HashMap<>();

        this.model = new EditeurNiveauModel();

        List<String> menuObjectif = model.getListeObjectif();
        this.objectifComboBox = new JComboBox<>(menuObjectif.toArray(new String[0]));

        List<String> pieces = model.getListePiece();
        this.pieceComboBox = new JComboBox<>(pieces.toArray(new String[0]));

        objectifsRestants = model.getListeObjectif();

        this.view = new EditeurNiveauView(this, objectifComboBox, pieceComboBox);
        this.view.setJeuView(jeuView);
        this.jeuModel = jeuModel;
        view.init();
        view.editeurPanel();
        chargement();
    }

    /**
     * Contrôle les boutons de l'éditeur de niveau
     */
    public void chargement(){
        view.getNextButton().addActionListener(e -> {
            String lesCoordonnees = view.getEtageCibleField().getText() + "," + view.getXField().getText() + "," + view.getYField().getText();
            if(lesCoordonnees.equals("") || !view.getXField().getText().matches("[A-Z]") || !view.getYField().getText().matches("[0-9]+") || !view.getEtageCibleField().getText().matches("[0-9]+")){
                view.showErrorBox("Veuillez entrer des coordonnées valides");
                return;
            }
            if(Integer.parseInt(view.getYField().getText()) >= tailleDuPlateau || view.getXField().getText().charAt(0)-'A' >= tailleDuPlateau){
                view.showErrorBox("Vous êtes en dehors du plateau");
                return;
            }
            if((Integer.parseInt(view.getEtageCibleField().getText()) >= nbEtage) || (Integer.parseInt(view.getEtageCibleField().getText()) < 0)){
                view.showErrorBox("Veuillez entrer un étage valide");
                return;
            }
            for(String s : objectifsData.values()){
                if(s.equals(lesCoordonnees)){
                    view.showErrorBox("Il y a déjà un objectif à cette position");
                    return;
                }
            }
            objectifsData.put(view.getObjectifComboBox().getSelectedItem().toString(), lesCoordonnees);
            view.getObjectifComboBox().removeItem(view.getObjectifComboBox().getSelectedItem());

            if (view.getObjectifComboBox().getItemCount() == 0){
                int nombreEtages = Integer.parseInt(view.getEtageField().getText());
                if (nombreEtages > 1) {
                    view.getEscalierXField().setText("");
                    view.getEscalierYField().setText("");
                    view.getEtageEscLabel().setText("Étage: 0");
                    view.getNextEscalierButton().putClientProperty("currentEtage", 0);
                    view.getNextEscalierButton().putClientProperty("totalEtages", nombreEtages - 1);
                    view.showCardEditeur("ESCALIERS");
                } else {
                    view.showCardEditeur("PIECES");
                }
            }
        });
        view.getNextEscalierButton().addActionListener(e -> {
            int currentEtage = (int) view.getNextEscalierButton().getClientProperty("currentEtage");
            int totalEtages = (int) view.getNextEscalierButton().getClientProperty("totalEtages");
            escaliersData.put(currentEtage+"", view.getEscalierXField().getText() + "," + view.getEscalierYField().getText());
            if (currentEtage < totalEtages) {
                currentEtage++;
                view.getEtageEscLabel().setText("Étage: " + currentEtage);
                view.getNextEscalierButton().putClientProperty("currentEtage", currentEtage);
                view.getEscalierXField().setText("");
                view.getEscalierYField().setText("");
            } else {
                view.showCardEditeur("PIECES");
            }
        });
        view.getValiderButton().addActionListener(e -> {
            nbEtage = Integer.parseInt(view.getEtageField().getText());
            if (nbEtage < 1 || nbEtage > 5) {
                view.showErrorBox("Veuillez entrer un nombre d'étages valide (entre 1 et 5)");
                return;
            }
            tailleDuPlateau = Integer.parseInt(view.getTaillePlateauField().getText());
            if (tailleDuPlateau > 26 || tailleDuPlateau < 5) {
                view.showErrorBox("Veuillez entrer une taille de plateau valide (entre 5 et 26)");
                return;
            }
            view.showCardEditeur("OBJECTIFS");
        });
        view.getNextPieceButton().addActionListener(e -> {
            if(view.getPieceField().getText().equals("") || !view.getPieceField().getText().matches("[0-9]+")){
                view.showErrorBox("Veuillez entrer un nombre de pièces valide");
                return;
            }
            pieceDisponible.put(view.getPieceComboBox().getSelectedItem().toString(), view.getPieceField().getText());
            view.getPieceComboBox().removeItem(view.getPieceComboBox().getSelectedItem());
            if(view.getPieceComboBox().getItemCount() == 0){
                view.showCardEditeur("TOTALPIECES");
            }
        });
        view.getPieceTermine().addActionListener(e -> {
            view.showCardEditeur("TOTALPIECES");
        });
        view.getTotalPieceValiderButton().addActionListener(e -> {
            if(view.getTotalPieceField().getText().equals("") || !view.getTotalPieceField().getText().matches("[0-9]+")){
                view.showErrorBox("Veuillez entrer un nombre de pièces valide (0 pour aucune limite)");
                return;
            }
            if (Integer.parseInt(view.getTotalPieceField().getText()) < 0) {
                view.showErrorBox("Veuillez entrer un nombre de pièces valide (0 pour aucune limite)");
                return;
            }
            totalPieces = Integer.parseInt(view.getTotalPieceField().getText());
            view.showCardEditeur("FORMULAIRE");
            reset();
        });
    }

    /**
     * Permet de sauvegarder les données et réinitialiser l'éditeur de niveau
     */
    public void reset(){
        model.enregistrerJson(nbEtage, tailleDuPlateau, objectifsData, escaliersData, pieceDisponible, totalPieces);
        jeuModel.getSave().retireNiveau(TypeDeNiveau.NORMAL, 0);
        this.objectifsData = new HashMap<>();
        this.escaliersData = new HashMap<>();
        this.objectifsRestants = model.getListeObjectif();
        view.getObjectifComboBox().removeAllItems();
        for(String objectif : objectifsRestants) {
            view.getObjectifComboBox().addItem(objectif);
        }

        this.pieceDisponible = new HashMap<>();
        view.getPieceComboBox().removeAllItems();
        for(String piece : model.getListePiece()) {
            view.getPieceComboBox().addItem(piece.toString());
        }
    }
}
