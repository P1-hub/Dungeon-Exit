package niveau;

public enum TypeDeNiveau {
    NORMAL("Niveau: ", "/niveaux/normaux/", true),
    DEFI("Defi: ", "/niveaux/defis/", true),
    MULTIJOUEUR("Duel: ","/niveaux/multijoueurs/", false),
    ALEATOIRE("Aleatoire", "", false)
    ;

    public final String cheminNiveau;
    public final String nomNiveau;
    public final boolean shouldSave;

    /**
     * Crée un nouveau type de niveau
     * @param nomNiveau Le nom du niveau (sur les boutons dans le menu Niveaux)
     * @param cheminNiveau Le chemin depuis ressources/ vers les niveaux
     * @param shouldSave Si le niveau devrait être sauvegardé dans la sauvegarde
     */
    TypeDeNiveau(String nomNiveau, String cheminNiveau, boolean shouldSave) {
        this.nomNiveau = nomNiveau;
        this.cheminNiveau = cheminNiveau;
        this.shouldSave = shouldSave;
    }
}
