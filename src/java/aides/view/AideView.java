package aides.view;

import aides.Aide;
import aides.TypeAide;
import utilitaire.Utilitaires;

import javax.swing.*;
import java.awt.*;

public class AideView extends JPanel {
    private final Aide aide;
    private final JButton sol, nextPiece, nextPlacement;
    private JLabel text;
    private final GridBagConstraints gbc = new GridBagConstraints();

   public AideView(Aide aide) {
       this.aide = aide;
       sol = new JButton("Existe-il une solution?");
       nextPlacement = new JButton("Prochain placement");
       nextPiece = new JButton("Prochaine piece");

       sol.addActionListener(b -> utiliserAide(TypeAide.EST_POSSIBLE));
       nextPlacement.addActionListener(b -> utiliserAide(TypeAide.COORDONNES));
       nextPiece.addActionListener(b -> utiliserAide(TypeAide.PROCHAINE_PIECE));

       setLayout(new GridBagLayout());
       gbc.ipady = 15;
       gbc.weightx = 15;
       gbc.gridwidth = 3;
       gbc.gridx = GridBagConstraints.RELATIVE;

       refresh();
   }

    /**
     * Ajoute les boutons pour les aides
     */
   public void addButtons() {
       add(sol, gbc);
       add(nextPlacement, gbc);
       add(nextPiece, gbc);
   }

    /**
     * Utilise une aide
     * @param type Le type d'aide utilisé
     * @see TypeAide
     */
   private void utiliserAide(TypeAide type) {
       afficheAide(aide.utiliserAide(type));
       refresh();
   }

    /**
     * Met à jour le nombre d'aides sur l'affichage
     */
   public void updateNBAides() {
       int nb = aide.getNbAides();
       add(new JLabel(), gbc);
       add(new JLabel("Nombre d'aides disponibles: " + nb + "/" + Aide.MAX_AIDES), gbc);
   }

    /**
     * Affiche le temps avant l'ajout d'une aide
     */
   public void afficheTempsAvantAjout() {
       int sec = aide.getSecondesLeft();
       String temps = (sec == -1) ? "MAX" : Utilitaires.formatMinSec(sec);
       add(new JLabel(), gbc);
       add(new JLabel("+1 aide dans: " + temps), gbc);
   }

   /**
    * Affiche "Recherche en cours..." si la recherche de solution est en cours
    */
   public void afficheEnAttente() {
       add(new JLabel(), gbc);
       add(new JLabel("Recherche en cours..."), gbc);
   }

    /**
     * Affiche le message d'un chemin fragmenté si le chemin du joueur est fragmenté
     */
   public void afficheFragmente() {
       add(new JLabel(), gbc);
       add(new JLabel("<html><p>Vous avez un chemin fragmenté, Pour pouvoir utiliser l'aide, </p><p>ayez un chemin en un seul morceau depuis la case Porte.</p></html>"), gbc);
   }

    /**
     * Affiche le résultat d'une aide sur le JPanel
     * @param aide Le résultat de l'aide à afficher
     * @see Aide.ResultatAide
     */
   public void afficheAide(Aide.ResultatAide aide) {
       if (text != null) remove(text);

       if (aide == null) {
           text = new JLabel("Aucune aide disponible!");
           text.setForeground(Color.RED);
           return;
       }

       if (!aide.isSolvable) {
           text = new JLabel("Le niveau ne peut pas être résolu à partir de cette position");
           return;
       }

       // Aide demandé: Niveau peut être résolu
       if (aide.nextPiece == null && aide.nextPlacement == null && aide.nextRotation == -1) {
           text = new JLabel("Le niveau peut être résolu à partir de cette position");
           text.setForeground(new Color(35, 196, 0));
           return;
       }

       if (aide.nextPiece != null) {
           text = new JLabel("Prochaine pièce a utiliser: " + aide.nextPiece);
           return;
       }

       if (aide.nextPlacement != null) {
            text = new JLabel("<html><p>La case sur laquelle il faut poser</p><p>la prochaine pièce a été affichée en vert sur le plateau</p></html>");
            return;
       }

       // Rotation
       text = new JLabel("La prochaine pièce doit être tournée " + aide.nextRotation + " fois depuis sa position originale");
   }

   public void afficheResAide() {
       if (text == null) return;
       add(new JSeparator(), gbc);
       gbc.gridy++;
       add(new JLabel(), gbc);
       add(text, gbc);
   }

   public void refresh() {
       removeAll();
       gbc.gridy = 0;
       updateNBAides();
       gbc.gridy++;
       afficheTempsAvantAjout();
       gbc.gridy++;

       if (aide.isReady()) addButtons();
       else if (aide.getEstFragemente()) afficheFragmente();
       else afficheEnAttente();

       gbc.gridy++;
       afficheResAide();

       revalidate();
       repaint();
   }


}
