package lancement;

import EditeurDeNiveau.EditeurNiveauControl;
import niveau.TypeDeNiveau;
import sauvegarde.Sauvegarde;
import sauvegarde.SaveData;
import sound.SoundManager;

public class JeuControl {
    private final JeuView view;
    private final JeuModel model;
    private final EditeurNiveauControl editeurNiveauControl;
    private final SoundManager soundManager = new SoundManager();

    /**
     * Crée la partie contrôle du cardlayout
     * @param view Partie visuel
     * @param model Partie modèle
     */
    public JeuControl(JeuView view, JeuModel model){
        this.view = view;
        this.model = model;
        init();
        changement();
        this.editeurNiveauControl = new EditeurNiveauControl(view, model);
    }

    /**
     * Initialise les panels de niveaux et de règles
     */
    private void init(){
        view.creationParametresPanel(soundManager);
        soundManager.playBackgroundMusic(model.getStyle());
    }


    /**
     * Permet le déplacement à l'aide des boutons entre les panels(niveaux, règles et plateau) 
     */
    private void changement(){
        view.getNiveauxButton().addActionListener(e -> switchCard("NIVEAUX"));
        view.getReglesButton().addActionListener(e -> switchCard("REGLES"));
        view.getPlateauButton().addActionListener(e -> switchCard("PLATEAU"));
        view.getParametresButton().addActionListener(e -> switchCard("PARAMETRES"));
        view.getEditeurButton().addActionListener(e -> switchCard("EDITEUR"));
        view.getAideButton().addActionListener(e -> switchCard("AIDE"));
    }

    /**
     * Change vers une autre card du cardlayout
     * @param card La nouvelle carte
     */
    private void switchCard(String card) {
        view.showCard(card.toUpperCase());
        view.revalidate();
        view.repaint();
        soundManager.playSound("click", model.getStyle());
    }

    /**
     * Demande l'arret du chrono, puis lance le panel de fin de niveau et joue le son de victoire
     */
    public void finNiveau(){
        model.stopChrono();
        model.getNiveauCourant().setAllowPlacement(false);

        int levelId = model.getNiveauCourant().getNum();
        int tempsFinal = model.getChrono();
        int aidesUtilisees = model.getNiveauCourant().getAide().getAidesUtilises();
        int nbPieces = model.getNiveauCourant().getNbPlace();
        int tours = model.getNiveauCourant().getNbMouvements();
        TypeDeNiveau type = model.getNiveauCourant().getType();
        SaveData.RecordNiveau prev = (type.shouldSave) ? model.getSave().getRecord(type, levelId) : null;

        view.afficherEcranFin(tempsFinal,aidesUtilisees, nbPieces, tours, prev);
        soundManager.playSound("victoryZ", model.getStyle());

        if (type.shouldSave) {
            model.getSave().addNiveau(type, levelId, tempsFinal, nbPieces, tours);
            Sauvegarde.sauvegarde(model.getSave());
            model.getView().updateNiveaux();
        }
    }

    /**
     * Est appelé pour mettre le son de fin lors d'un niveau multijoueur
     */
    public void finMultijoueur(){
        soundManager.playSound("victoryZ", model.getStyle());
    }

    /**
     * Joue la musique de fond
     */
    public void playBgmMusic() {
        soundManager.stopBackgroundMusic();
        soundManager.playBackgroundMusic(model.getStyle());
    }

    public SoundManager getSoundManager() { return soundManager; }
}
