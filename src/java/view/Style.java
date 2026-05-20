package view;

import java.io.File;
import java.net.URL;

public enum Style {
    CLAIR("clair"),
    SOMBRE("sombre");

    private final String style;

    /**
     * Crée un nouveau style. Le dossier du style doit se situer dans
     * {@code src/view/image}
     * @param folder Le nom du répertoire principal
     * @throws IllegalArgumentException si le dossier n'existe pas, ou qu
     */
    Style(String folder) {
        style = "/styles/" + folder + "/";

        File dir = new File(getClass().getResource(style).getFile());
        if (!dir.exists() || !dir.isDirectory()) throw new IllegalArgumentException("Ce style n'existe pas!");
        File[] files = dir.listFiles();
        if (files == null || files.length == 0) throw new IllegalArgumentException("Ce style ne contient aucun fichier!");

    }

    /**
     * Retourne le chemin associé au nom de ficher donné en argument pour le style actuel
     * <b>Retourne le chemin pour le style clair s'il n'existe pas pour le style actuel</b>
     * @param name Le nom du fichier
     * @return Le chemin associé pour le style actuel, ou pour le style clair s'il n'existe pas dans le style demandé
     * @throws IllegalArgumentException si le fichier fourni n'existe dans aucun style
     */
    public String getPathToFile(String name) {
        URL path = getClass().getResource(style + name);
        if (path == null) {
            if (this == CLAIR) throw new IllegalArgumentException("Ce fichier n'existe pas!");
            return CLAIR.getPathToFile(name);
        }

        return path.getFile();
    }



}
