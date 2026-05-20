package sauvegarde;

import com.google.gson.*;
import niveau.TypeDeNiveau;
import view.Style;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

/**
 * Classe permettant de sauvegarder et charger des données
 */
public class Sauvegarde {

    /**
     * Le nom du fichier de sauvegarde
     */
    private static final String FICHIER = "sauvegarde.json";

    /**
     * Retourne le fichier contenant la sauvegarde, ou le crée si nécessaire.
     * @return Le fichier contenant la sauvegarde
     */
    private static File getOrCreateFile() {
        try {
            URL url = Sauvegarde.class.getResource(FICHIER);
            if (url == null) {
                File f = new File(Sauvegarde.class.getResource("/").getFile() + FICHIER);
                if (f.createNewFile()) {
                    sauvegarde(new SaveData());
                }
                return f;
            }
            return new File(url.getPath());
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Sauvegarde les données du joueur
     * @param save Les données à sauvegarder
     * @see SaveData
     */
    public static void sauvegarde(SaveData save) {
        JsonObject data = new JsonObject();

        JsonObject completed = new JsonObject();
        for (Map.Entry<TypeDeNiveau, HashMap<Integer, SaveData.RecordNiveau>> type : save.data.entrySet()) {
            TypeDeNiveau typeDeNiveau = type.getKey();

            JsonArray levels = new JsonArray();
            for (Map.Entry<Integer, SaveData.RecordNiveau> record : type.getValue().entrySet()) {
                SaveData.RecordNiveau recordNiveau = record.getValue();

                JsonObject recordData = recordNiveau.toJson(record.getKey());
                levels.add(recordData);
            }
            completed.add(typeDeNiveau.toString().toLowerCase(), levels);
        }

        data.add("levels_completed", completed);

        data.add("settings", save.getParametres().toJson());

        saveJsonObject(data);
    }

    /**
     * Sauvegarde un élément en Json
     * @param obj L'élément à sauvegarder
     */
    private static void saveJsonObject(JsonObject obj) {
        File file = getOrCreateFile();
        if (file == null) return;
        try (FileWriter writer = new FileWriter(file)) {
            Gson gson = new GsonBuilder().setPrettyPrinting().create();
            String json = gson.toJson(JsonParser.parseString(obj.toString()));
            writer.write(json);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Lit les données contenu dans le fichier de sauvegarde, et renvoie les données correspondantes
     * @return Les données contenu dans le fichier de sauvegarde
     * @see SaveData
     */
    public static SaveData readData() {
        SaveData saveData = new SaveData();
        File file = getOrCreateFile();
        if (file == null) return saveData;

        try (FileReader reader = new FileReader(file)) {
            JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
            JsonObject levels = json.getAsJsonObject("levels_completed");
            if (levels == null) return saveData;

            for (Map.Entry<String, JsonElement> type : levels.entrySet()) {
                TypeDeNiveau niv = TypeDeNiveau.valueOf(type.getKey().toUpperCase());
                for (JsonElement record : type.getValue().getAsJsonArray()) {
                    JsonObject data = record.getAsJsonObject();
                    saveData.addNiveau(niv, data);
                }
            }

            JsonObject settings = json.getAsJsonObject("settings");
            if (settings == null) return saveData;
            Style style = Style.valueOf(settings.get("style").getAsString());
            double volume = settings.get("volume").getAsDouble();

            saveData.getParametres().setVolume(volume);
            saveData.getParametres().setStyle(style);

        } catch (IOException | NullPointerException | IllegalStateException | IllegalArgumentException e) {
            System.err.println("Sauvegarde corrompue, création d'une nouvelle sauvegarde...");
            e.printStackTrace();

            // Ecrase les données
            SaveData nouveau = new SaveData();
            sauvegarde(nouveau);
            return nouveau;
        }
        return saveData;
    }
}
