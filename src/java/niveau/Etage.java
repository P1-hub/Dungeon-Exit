package niveau;

import plateau.Plateau;
import utilitaire.Coordonnees;

import java.util.ArrayList;
import java.util.List;


public class Etage {
    private final int etage;
    private final Plateau plateau;
    private final List<Coordonnees> escalier;

    /**
     * Crée un étage
     * @param etage Le numéro de l'étage
     * @param taille La taille du plateau de cet étage
     */
    public Etage(int etage, int taille){
        this.etage = etage;
        this.plateau = new Plateau(taille);
        this.escalier = new ArrayList<>();
    }

    /**
     * Permet d'obtenir le plateau de l'étage
     * @return Le plateau
     */
    public Plateau getPlateau(){
        return plateau;
    }

    /**
     * Permet d'obtenir le numéro de l'étage
     * @return Le numéro de l'étage
     */
    public int getEtage(){
        return etage;
    }

    /** 
     * Permet d'ajouter les coordonées de l'escalier et l'étage de sa destination au Map d'escalier
     * @param coords Les coordonées de l'escalier
     */
    public void ajouterEscalier(Coordonnees coords){
        escalier.add(coords);
    }

    /**
     * Vérifie si une case est un escalier à des coordonnées données
     * @param coords Coordonnées de la case à vérifier
     * @return Vrai si la case est un escalier, faux sinon
     */
    public boolean estEscalier(Coordonnees coords){
        return escalier.contains(coords);
    }
}
