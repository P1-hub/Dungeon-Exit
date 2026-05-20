package niveau;

/**
 * Une exception pour les niveaux invalides
 */
public class InvalidLevelException extends RuntimeException {

    /**
     * Renvoie une nouvelle exception avec le message d'erreur donné
     * @param s Le message d'erreur
     */
    public InvalidLevelException(String s) { super(s); }

    /**
     * Renvoie une nouvelle exception sans message d'erreur
     */
    public InvalidLevelException() { super(); }
}

