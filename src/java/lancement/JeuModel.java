package lancement;

import niveau.Level;
import plateau.Plateau;
import sauvegarde.Sauvegarde;
import sauvegarde.SaveData;
import view.Style;

import java.util.Timer;
import java.util.TimerTask;

public class JeuModel {
    private Plateau plateauNiveau;
    private Level niveauCourant;
    private int secondesEcoules = 0;
    private Timer chrono;

    private final SaveData save = Sauvegarde.readData();
    private final JeuView jeuView;
    private final JeuControl jeuControl;

    /**
     * Crée la partie modèle du cardlayout
     */
    public JeuModel() {
        jeuView = new JeuView(this);
        jeuControl = new JeuControl(jeuView, this);

        jeuControl.playBgmMusic();
        jeuControl.getSoundManager().setVolume(save.getParametres().getVolume());
    }

    public JeuView getView() { return jeuView; }
    public JeuControl getControl() { return jeuControl; }

    /**
     * Permet de configurer le plateau qui sera joué
     * @param pl le plateau donner
     */
    public void setPlateau(Plateau pl){
        plateauNiveau = pl;
    }

    /**
     * Permet d'obtenir le plateau joué
     * @return le plateau actuellement utilisé
     */
    public Plateau getPlateau(){
        return plateauNiveau;
    }

    /**
     * Permet de configurer le niveau courant
     * @param niveau Le niveau courant
     */
    public void setNiveauCourant(Level niveau){
        niveauCourant = niveau;
    }

    /**
     * Permet d'obtenir le niveau courant
     * @return Le niveau courant
     */
    public Level getNiveauCourant(){
        return niveauCourant;
    }

    /**
     * Démarre le chrono
     */
    public void startChrono() {
        if (chrono != null) { stopChrono();}
        secondesEcoules = 0;
        chrono = new Timer();
        chrono.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                secondesEcoules++;
            }
        }, 1000, 1000);
    }

    /**
     * Arrête le chronomètre actuel chrono
     */
    public void stopChrono() {
        if (chrono != null) {
            chrono.cancel();
            chrono = null;
        }
    }

    /**
     * permet d'obtenir le temps au chrono
     * @return le nombre de secondes écoulées
     */
    public int getChrono() { return secondesEcoules; }

    /**
     * Change le style utilisé par le jeu
     * @param style Le nouveau style
     * @see Style
     */
    public void setStyle(Style style) {
        save.getParametres().setStyle(style);
        Sauvegarde.sauvegarde(save);
    }

    /**
     * Obtient le style actuel
     * @return Le style actuel
     * @see Style
     */
    public Style getStyle() { return save.getParametres().getStyle(); }

    /**
     * Change le volume de la musique du joueur
     * @param volume Le nouveau volume
     */
    public void setVolume(double volume) {
        jeuControl.getSoundManager().setVolume(volume);
        save.getParametres().setVolume(volume);
        Sauvegarde.sauvegarde(save);
    }

    /**
     * Obtient le volume utilisé par le jeu
     * @return Le volume utilisé
     */
    public double getVolume() { return save.getParametres().getVolume(); }

    /**
     * Retourne la sauvegarde du joueur
     * @return La sauvegarde
     * @see SaveData
     */
    public SaveData getSave() { return save; }
}
