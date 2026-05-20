package utilitaire;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Représente un minuteur
 */
public class Minuteur {
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
    private final int startingSec;
    private int current;
    private final MinuteurListener listener;
    private boolean running = false;

    /**
     * Crée un minuteur
     * @param secs Le nombre de secondes sur le minuteur
     * @param listener L'écouteur à appeler
     * @see MinuteurListener
     */
    public Minuteur(int secs, MinuteurListener listener) {
        startingSec = secs;
        this.listener = listener;
    }

    /**
     * Démarre le minuteur
     */
    public void start() {
        if (running) return;
        current = startingSec + 1;
        running = true;
        scheduler.scheduleAtFixedRate(this::run, 0, 1, TimeUnit.SECONDS);
    }

    /**
     * Est appelé toutes les secondes, exécute les tâches liées au minuteur
     */
    private void run() {
        current--;

        if (current == 0) {
            end();
            return;
        }

        listener.onTick(current);

    }

    /**
     * Est appelé lorsque le minuteur atteint 0
     */
    private void end() {
        running = false;
        scheduler.shutdown();
        listener.onEnd();
    }

    /**
     * Termine de force le minuteur, <b>n'appelle pas {@code MinuteurListener.onEnd()}</b>
     */
    public void forceStop() {
        running = false;
        scheduler.shutdown();
    }

    /**
     * Retourne le nombre de secondes restantes sur ce minuteur
     * @return le nombre de secondes restantes sur ce minuteur
     */
    public int getSecondesLeft() { return Math.min(current, startingSec); }

    /**
     * L'interface d'appel des Minuteurs
     */
    public interface MinuteurListener {
        /**
         * Est appelé chaque seconde après l'activation du minuteur
         * @param secondsLeft Le nombre de secondes restantes sur le minuteur
         */
        default void onTick(int secondsLeft) {}

        /**
         * Est appelé lorsque le minuteur se termine
         * <b>Il n'est pas appelé si le minuteur est terminé de force</b>
         */
        default void onEnd() {}
    }
}
