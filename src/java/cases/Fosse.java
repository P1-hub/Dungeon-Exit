package cases;

/**
 * Une case représentant un fossé
 */
public class Fosse extends Case {
    public static final Fosse instance = new Fosse();

    public Fosse() { super(false, false, true, "fosse.png"); }

    @Override
    public Fosse clone() { return Fosse.instance; }

    @Override
    public String toString() { return "☒"; }
}
