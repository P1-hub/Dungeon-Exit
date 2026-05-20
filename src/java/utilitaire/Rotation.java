package utilitaire;

public enum Rotation {
    NONE(),
    ROTATION_90(Mouvement.DROITE, Mouvement.GAUCHE, Mouvement.HAUT, Mouvement.BAS),
    ROTATION_INVERSE_90(Mouvement.GAUCHE, Mouvement.DROITE, Mouvement.BAS, Mouvement.HAUT),
    INVERSE(Mouvement.BAS, Mouvement.HAUT, Mouvement.DROITE, Mouvement.GAUCHE),
    HORIZONTAL(Mouvement.BAS, Mouvement.HAUT),
    VERTICAL(Mouvement.HAUT, Mouvement.BAS, Mouvement.DROITE, Mouvement.GAUCHE);

    public final Mouvement[] rotation;

    /**
     * Crée un nouveau axe de rotation<br>
     * <b>Note: Les mouvements sans correspondance renverront eux même</b>
     * @param symetrie La liste des mouvements qui correspondent à chaque mouvement dans Mouvement (dans l'ordre de Mouvement)
     * @see Mouvement
     */
    Rotation(Mouvement... symetrie) {
        rotation = symetrie;
    }

    /**
     * Applique une rotation sur un mouvement
     * @param m Mouvement sur lequel appliquer la rotation
     * @return Le mouvement après application de la rotation
     */
    public Mouvement apply(Mouvement m) {
        try {
            return rotation[m.ordinal()];
        } catch (ArrayIndexOutOfBoundsException e) {
            return m;
        }
    }

    /**
     * Applique une rotation sur une liste de mouvement
     * @param m Mouvements sur lesquels appliquer la rotation
     * @return Les mouvements après application de la rotation
     */
    public Mouvement[] apply(Mouvement... m) {
        Mouvement[] res = new Mouvement[m.length];
        for (int i = 0; i < m.length; i++) {
            res[i] = apply(m[i]);
        }
        return res;
    }

    /**
     * Retourne le mouvement associé après n applications de la rotation
     * @param m Le mouvement sur lequel faire la rotation
     * @param n Le nombre de rotations à faire
     * @return le mouvement associé après applications de n rotation
     */
    public Mouvement applyN(Mouvement m, int n) {
        // Un cycle peut durer au maximum le nombre de mouvements
        n = n % Mouvement.values().length;
        if (n < 0) throw new IllegalArgumentException("n doit être positif!");
        if (n == 0) return m;
        return applyN(apply(m), n - 1);
    }

    /**
     * Retourne les mouvements associé après n applications de la rotation
     * @param m La liste des mouvements sur lesquels faire la rotation
     * @param n Le nombre de rotations à faire
     * @return la liste des mouvements associés après applications de n rotation
     */
    public Mouvement[] applyN(Mouvement[] m, int n) {
        // Un cycle peut durer au maximum le nombre de mouvements
        n = n % Mouvement.values().length;
        if (n < 0) throw new IllegalArgumentException("n doit être positif!");
        if (n == 0) return m;
        return applyN(apply(m), n - 1);
    }
}
