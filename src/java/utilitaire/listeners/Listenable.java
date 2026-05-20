package utilitaire.listeners;

import java.util.EventListener;

public interface Listenable<T extends EventListener> {

    /**
     * Ajoute un écouteur
     * @param listener L'écouteur
     */
    void addListener(T listener);

    /**
     * Retire un écouteur
     * @param listener L'écouteur
     */
    void removeListener(T listener);
}
