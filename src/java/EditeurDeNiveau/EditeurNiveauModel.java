package EditeurDeNiveau;

import cases.ObjectifType;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import pieces.Piece;

import java.io.FileWriter;
import java.io.IOException;
import java.util.*;

public class EditeurNiveauModel {

    /**
     * Chemin vers le fichier JSON de niveau personnalisé
     */
    private static final String NIVEAUPERSO = "niveau0.json";

    /**
     * Liste des objectifs
     * @return Liste des objectifs
     */
    public List<String> getListeObjectif(){
        ObjectifType[] objtypes = ObjectifType.values();
        List<String> objectifsRestants = new ArrayList<>();
        for (ObjectifType objtype : objtypes) {
            if (objtype == ObjectifType.ESCALIER) continue;
            objectifsRestants.add(objtype.toString());
        }
        return objectifsRestants;
    }

    public List<String> getListePiece(){
        List<String> pieces = new ArrayList<>();
        for (Piece piece : Piece.values()) {
            pieces.add(piece.toString());
        }
        return pieces;
    }

    /**
     * Enregistre le niveau personnalisé au format JSON
     * @param nbEtage Nombre d'étages
     * @param tailleDuPlateau Taille du plateau
     * @param objectif Objectifs à placer
     * @param escalier Escaliers à placer
     */
    public void enregistrerJson(int nbEtage, int tailleDuPlateau, HashMap<String, String> objectif, HashMap<String, String> escalier, HashMap<String, String> piece, int totalPieces) {
        Gson gson = new GsonBuilder().setPrettyPrinting().create();

        List<Map<String, Object>> etages = new ArrayList<>();

        for (int i = 0; i < nbEtage; i++) {
            Map<String, Object> etage = new LinkedHashMap<>();
            etage.put("index", i);
            etage.put("taille_plateau", tailleDuPlateau);

            Map<String, Map<String, Object>> objectifsEtage = new LinkedHashMap<>();

            for (Map.Entry<String, String> entry : objectif.entrySet()) {
                String nomObjectif = entry.getKey();
                String[] parts = entry.getValue().split(",");
                int etageIndex = Integer.parseInt(parts[0]);

                if (etageIndex == i) {
                    String x = parts[1];
                    int y = Integer.parseInt(parts[2]);
                    objectifsEtage.put(nomObjectif, Map.of("x", x, "y", y));
                }
            }

            String etageStr = String.valueOf(i);
            if (escalier.containsKey(etageStr)) {
                String[] parts = escalier.get(etageStr).split(",");
                String x = parts[0];
                int y = Integer.parseInt(parts[1]);
                objectifsEtage.put("ESCALIER", Map.of("x", x, "y", y));
            }

            etage.put("objectifs", objectifsEtage);
            etages.add(etage);
        }

        Map<String, Object> json = new LinkedHashMap<>();
        json.put("numero", 0);
        json.put("nbEtages", nbEtage);
        if(piece.size() > 0) {
            json.put("piece_dispo", piece);
        }
        if(totalPieces > 0) {
            json.put("pieces_limite", totalPieces);
        }
        json.put("etages", etages);

        String jsonString = gson.toJson(json);
        try (FileWriter writer = new FileWriter(getClass().getResource("/niveaux/normaux/"+NIVEAUPERSO).getFile())) {
            writer.write(jsonString);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
