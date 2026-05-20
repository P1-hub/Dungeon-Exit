package utilitaire;

public class Coordonnees extends Pair<Integer, Integer> {
    /**
     * Permet de créer les coordonnées numériques d'une case
     * @param x la coordonnée x
     * @param y la coordonnée y
     */
    public Coordonnees(int x, int y) {
        super(x, y);
    }

    public Coordonnees(int x, char y) {
        this(x, (int) Character.toUpperCase(y) - 'A');
    }

    /**
     * Permet de connaître la coordonnée x
     * @return la coordonnée x
     */
    public int getX(){
        return getFirst();
    }

    /**
     * Permet de connaître la coordonnée y sous forme de caractère
     * @return la coordonnée y sous forme de caractère
     */
    public char getNotationY() {
        return (char) (getSecond() + 'A');
    }

    /**
     * Retourne la coordonnée y
     * @return La coordonnée y
     */
    public int getY() { return getSecond(); }

    /**
     * Renvoie les coordonnées sous forme de (X, Y), avec y comme caractère<br>
     * Exemple: {@code (1, 'A')}
     * @return Renvoie les coordonnées sous forme de (X, Y), avec y comme caractère
     */
    public Pair<Integer, Character> getNotation() {
        return new Pair<>(getFirst(), getNotationY());
    }

    /**
     * Renvoie de nouvelles coordonées décalés des arguments données
     * @param dx Le décalage en x
     * @param dy Le décalage en y
     * @return Nouvelles coordonées de la forme (x + dx, y + dy)
     */
    public Coordonnees decale(int dx, int dy) {
        return new Coordonnees(getX() + dx, getY() + dy);
    }

    /**
     * Renvoie de nouvelles coordonées décalés des arguments données
     * @param c Les coordonnées de décalage
     * @return Nouvelles coordonées de la forme (x + c.x, y + c.y)
     */
    public Coordonnees decale(Pair<Integer, Integer> c) {
        return decale(c.getFirst(), c.getSecond());
    }
    
    /**
     * Renvoie la distance en nombre de cases entre deux points
     * @param c Les coordonnées avec lequel calculer la distance
     * @return Nombre de cases entre les deux points
     */
    public int getDistanceCases(Coordonnees c) {
    	return Math.abs(getX() - c.getX()) +  Math.abs(getY() - c.getY());
    }
    
    /**
     * Retourne la distance entre 2 points
     * @param c Point avec lequel calculer la distance
     * @return Distance entre les deux points
     */
    public double getDistance(Coordonnees c) {
    	return Math.sqrt(Math.pow(getX() - c.getX(), 2) + Math.pow(getY() - c.getY(), 2));
    }

    /**
     * Retourne les coordonnées opposés à celui-ci
     * @return les coordonnées opposés à celui-ci
     */
    public Coordonnees getOppose() { return new Coordonnees(-getX(), -getY()); }

    /**
     * Applique une série de mouvements et renvoie la coordonnée de fin
     * @param mouvements Les mouvements à appliquer
     * @return La coordonnée de fin après que tous les mouvements soient appliqués
     */
    public Coordonnees apply(Mouvement[] mouvements) {
        Coordonnees c = this;
        for (Mouvement m : mouvements) {
            c = m.apply(c);
        }
        return c;
    }

    /**
     * Applique une série de mouvements et renvoie la coordonnée de fin
     * @param mouvement Les mouvements à appliquer
     * @return La coordonnée de fin après que tous les mouvements soient appliqués
     */
    public Coordonnees apply(Mouvement mouvement) { return mouvement.apply(this); }

    @Override
    public String toString() {
        return "(" + getX() + ", " + getNotationY() + ")";
    }
}
