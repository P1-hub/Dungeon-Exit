package cases;

/**
 * Les objectifs du jeu à atteindre.
 * Ils sont listés dans l'ordre du parcours
 */
public enum ObjectifType {
    PORTE("Porte", 'P',"start.png"),
    CLE("Clé", 'K',"key.png"),
    COFFRE("Coffre", 'C',"chest.png"),
    MONSTRE("Monstre", 'M',"monster.png"),
    SORTIE("Sortie", 'S',"end.png"),
    ESCALIER("Escalier", 'E',"stairs.png");
    

    public final String objectif;
    public final char representation;
    public final String image;

    /**
     * Création d'un objectif
     * @param objectif le nom de l'objectif
     * @param representation Le charactère affiché pour représenter l'objectif dans Objectif.toString()
     */
    ObjectifType(String objectif, char representation, String image) {
        this.objectif = objectif;
        this.representation = representation;
        this.image=image;
    }

    /**
     * Retourne l'objectif suivant dans la liste, ou {@code null} si c'est le dernier
     * @return l'objectif suivant dans la liste, ou {@code null} si c'est le dernier
     */
    public ObjectifType getSuivant() {
        try {
            return ObjectifType.values()[this.ordinal() + 1];
        } catch (ArrayIndexOutOfBoundsException e) {
            return null;
        }
    }

    /**
     * Retourne l'objectif précédent dans la liste, ou {@code null} si c'est le premier
     * @return l'objectif précédent dans la liste, ou {@code null} si c'est le premier
     */
    public ObjectifType getPrecedent() {
        try {
            return ObjectifType.values()[this.ordinal() - 1];
        } catch (ArrayIndexOutOfBoundsException e) {
            return null;
        }
    }
}
