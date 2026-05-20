package view;

import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class ReglesView extends JPanel {
    private final List<String> paragraphes = new ArrayList<>();
    private final List<ImageIcon> images = new ArrayList<>();
    private JScrollPane scrollPane;


    public ReglesView() throws IOException {
        update();
    }

    private void updateParagraphes() throws IOException {
        File reglesFile = new File(getClass().getResource("/regles/regles.txt").getFile());
        if (!reglesFile.exists()) throw new FileNotFoundException("Dossier de règles inexistant.");

        paragraphes.clear();

        try (BufferedReader reader = new BufferedReader(new FileReader(reglesFile))) {
            StringBuilder paragraphe = new StringBuilder();
            String line;

            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    if (!paragraphe.isEmpty()) {
                        paragraphes.add(paragraphe.toString().trim());
                        paragraphe.setLength(0);
                    }
                } else {
                    paragraphe.append(line).append(" ");
                }
            }
            if (!paragraphe.isEmpty()) {
                paragraphes.add(paragraphe.toString().trim());
            }
        }
    }

    private void updateImages() throws IOException {
        images.clear();
        File imagesDirectory = new File(getClass().getResource("/regles/images").getFile());

        if(!imagesDirectory.exists() || !imagesDirectory.isDirectory()){
            throw new FileNotFoundException("Dossier d'images inexistant.");
        }

        File[] imageFiles = imagesDirectory.listFiles((dir, name) -> name.toLowerCase().matches(".*\\.(png|jpg|jpeg|gif)"));
        if (imageFiles != null) {
            for (File imgFile : imageFiles) {
                images.add(new ImageIcon(imgFile.getAbsolutePath()));
            }
        }
    }

    private void creationReglesPanel() {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        int maxTaille = Math.max(paragraphes.size(), images.size());
        int maxImageWidth = Toolkit.getDefaultToolkit().getScreenSize().height;

        for (int i = 0; i < maxTaille; i++) {
            if (i < paragraphes.size()) {
                JLabel reglesLabel = new JLabel("<html><p style='width:965px;font-size:16px;'>" + paragraphes.get(i) + "</p></html>");
                reglesLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
                add(reglesLabel);
            }
            if (i < images.size()) {
                ImageIcon originalIcon = images.get(i);
                Image originalImage = originalIcon.getImage();
                int newHeight = (originalImage.getHeight(null) * maxImageWidth) / originalImage.getWidth(null);
                Image resizedImage = originalImage.getScaledInstance(maxImageWidth, newHeight, Image.SCALE_SMOOTH);
                JLabel imageLabel = new JLabel(new ImageIcon(resizedImage));
                add(imageLabel);
            }
        }

            scrollPane = new JScrollPane(this, JScrollPane.VERTICAL_SCROLLBAR_ALWAYS, JScrollPane.HORIZONTAL_SCROLLBAR_ALWAYS);
    }

    public void update() throws IOException {
        updateParagraphes();
        updateImages();
        creationReglesPanel();
    }

    public JScrollPane getScrollPane() { return scrollPane; }


}
