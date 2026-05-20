package utilitaire;

import java.awt.Graphics;
import java.awt.Image;
import java.io.File;
import java.io.IOException;

import javax.imageio.ImageIO;
import javax.swing.JPanel;

public class ImagePanel extends JPanel{
    private Image image;

    /**
     * Crée l'image en suivant le chemin indiqué
     * @param cheminImage Chemin de l'image
     */
    public ImagePanel(String cheminImage) {
        try {
            image = ImageIO.read(new File(cheminImage));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if(image!=null){
            g.drawImage(image, 0, 0, getWidth(), getHeight(), this);
        }
    }

    /**
     * Permet de recréé l'image puis de la rafraîchir
     * @param cheminImage Chemin de l'image
     */
    public void setImage(String cheminImage){
        try {
            this.image = ImageIO.read(new File(cheminImage));;
            repaint();
        } catch (Exception e) {
            e.printStackTrace();
        }
        
    }
}
