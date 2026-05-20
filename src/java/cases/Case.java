package cases;

/**
 * Représente une case, qui peut être placée dessus ou non.
 */
public class Case {
    /**
     * Représente une case vide qui peut être placée dessus, ne bloque pas le placement autour, et
     */
    public static final Case instance = new Case();
    private final boolean canPlaceOn;
    private final boolean bloquePlacement;
    private final boolean bloquePont;
    private final String image;

    /**
     * Crée une nouvelle case
     * @param canPlaceOn {@code true} si une pièce peut être placée dessus, {@code false} sinon
     * @param bloquePlacement {@code true} si une pièce peut être placée autour de cette case, {@code false} sinon
     * @param bloquePont {@code true} si un pont peut être placé par-dessus, {@code false} sinon
     * @param image Lien vers l'image de la case
     */
    public Case(boolean canPlaceOn, boolean bloquePlacement, boolean bloquePont, String image) {
        this.bloquePlacement = bloquePlacement;
        this.canPlaceOn = canPlaceOn;
        this.bloquePont = bloquePont;
        this.image = image;
    }

    /**
     * Crée une nouvelle case
     * @param canPlaceOn {@code true} si une pièce peut être placée dessus, {@code false} sinon
     * @param bloquePlacement {@code true} si une pièce peut être placée autour de cette case, {@code false} sinon
     * @param bloquePont {@code true} si un pont peut être placé par-dessus, {@code false} sinon
     */
    public Case(boolean canPlaceOn, boolean bloquePlacement, boolean bloquePont) { this(canPlaceOn, bloquePlacement, bloquePont, "case_basic.png"); }

    /**
     * Crée une nouvelle case
     * @param canPlaceOn {@code true} si une pièce peut être placée dessus, {@code false} sinon
     */
    public Case(boolean canPlaceOn) { this(canPlaceOn, false, !canPlaceOn); }

    /**
     * Crée une nouvelle case
     */
    protected Case() { this(true); }

    public boolean canPlaceOn() { return canPlaceOn; }
    public String getImage() { return image; }
    public boolean bloquePlacement() { return bloquePlacement; }
    public boolean bloquePont() { return bloquePont; }

    @Override
    public String toString() { return "□"; }

    @Override
    public Case clone() {
        return new Case(canPlaceOn, bloquePlacement, bloquePont, image);
    }
}
