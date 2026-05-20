package utilitaire;

/**
 * Une énumération représentant différents mouvements
 */
public enum Mouvement {
    HAUT(0, -1),
    BAS(0, 1),
    GAUCHE(-1, 0),
    DROITE(1, 0);

    public final int dx, dy;
    public final Coordonnees deplacement;

    /**
     * Crée un nouveau type de mouvement
     * @param dx Changement en x
     * @param dy Changement en y
     */
    Mouvement(int dx, int dy) {
        this.dx = dx;
        this.dy = dy;
        deplacement = new Coordonnees(dx, dy);
    }

    /**
     * Applique le mouvement donné sur des coordonnées
     * @param start Les coordonnées sur lequel appliquer le mouvement
     * @return Les coordonnées après application du mouvement
     */
    public Coordonnees apply(Coordonnees start) {
        return start.decale(dx, dy);
    }

    /**
     * Applique le mouvement inverse sur des coordonnées
     * @param start Les coordonnées sur lequel appliquer le mouvement
     * @return Les coordonnées après application du mouvement
     */
    public Coordonnees reverse(Coordonnees start) { return start.decale(-dx, -dy); }

    /**
     * Retourne le mouvement opposé à celui-ci
     * @return Le mouvement opposé
     */
    public Mouvement inverse() { return Rotation.INVERSE.apply(this); }

    /**
     * Retourne le mouvement associé après une rotation de 90°
     * @return le mouvement associé après une rotation de 90°
     */
    public Mouvement rotation90() { return Rotation.ROTATION_90.apply(this); }

    /**
     * Retourne le mouvement associé après une rotation de -90°
     * @return le mouvement associé après une rotation de -90°
     */
    public Mouvement rotationInverse90() { return Rotation.ROTATION_INVERSE_90.apply(this); }

    /**
     * Retourne le mouvement associé après n rotation de 90°
     * @param n Le nombre de rotations de 90° à faire
     * @return le mouvement associé après n rotation de 90°
     */
    public Mouvement rotation90n(int n) {
        n = n % 4;
        if (n == 0) return this;
        if (n == 2 || n == -2) return inverse();
        if (n < 0) return rotationInverse90().rotation90n(n + 1);
        return rotation90().rotation90n(n - 1);
    }
}
