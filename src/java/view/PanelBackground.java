package view;

import java.awt.Dimension;

import javax.swing.JLayeredPane;
import javax.swing.JPanel;

import utilitaire.ImagePanel;

public class PanelBackground extends JLayeredPane{
    private ImagePanel backgroundPanel;

    public PanelBackground(JPanel panel, Style style, String fichier, int width, int height){
        setPreferredSize(new Dimension(width, height));
        backgroundPanel = new ImagePanel(style.getPathToFile(fichier));
        backgroundPanel.setBounds(0,0,width,height);
        backgroundPanel.setOpaque(false);
        add(backgroundPanel, Integer.valueOf(0));
        panel.setBounds(0,0,width,height);
        panel.setOpaque(false);
        add(panel, Integer.valueOf(1));
    }
    
}
