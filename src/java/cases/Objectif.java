package cases;

/**
 * Une case contenant un Objectif
 * @see Case
 * @see ObjectifType
 */
public class Objectif extends Case {
    private final ObjectifType type;

    public Objectif(ObjectifType type) {
        super(false, true, true);
        this.type = type;
    }

    /**
     * Permet de connaître l'objectif de la case
     * @return l'objectif de la case
     */
    public ObjectifType getObjectifsType(){
        return type;
    }

    @Override
    public String toString() { return String.valueOf(type.representation); }

    @Override
    public Objectif clone() {
        return new Objectif(type);
    }
}
