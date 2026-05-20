package sauvegarde;

import com.google.gson.JsonObject;
import niveau.TypeDeNiveau;
import view.Style;

import java.util.HashMap;

/**
 * Représente une sauvegarde d'un joueur
 */
public class SaveData {
    protected final HashMap<TypeDeNiveau, HashMap<Integer, RecordNiveau>> data = new HashMap<>();
    protected final Parametres parametres = new Parametres(Style.CLAIR, 0.5);

    /**
     * Ajoute les données d'un niveau dans la sauvegarde
     * @param niveau Le type de niveau
     * @param id Le numéro du niveau
     * @param record Les records à sauvegarder
     * @see RecordNiveau
     */
    public void addNiveau(TypeDeNiveau niveau, int id, RecordNiveau record) {
        HashMap<Integer, RecordNiveau> records = data.getOrDefault(niveau, new HashMap<>());

        RecordNiveau prev = records.getOrDefault(id, record);

        int temps = Math.min(prev.secondes, record.secondes);
        int pieces = Math.min(prev.piecesUtilises, record.piecesUtilises);
        int tours = Math.min(prev.nbMouvements, record.nbMouvements);

        records.put(id, new RecordNiveau(temps, pieces, tours));
        data.put(niveau, records);
    }

    /**
     * Ajoute les données d'un niveau dans la sauvegarde
     * @param niveau Le type de niveau
     * @param data Les données (en json) du niveau
     */
    public void addNiveau(TypeDeNiveau niveau, JsonObject data) {
        int id = data.get("id").getAsInt();
        RecordNiveau recordNiveau = new RecordNiveau(data);
        addNiveau(niveau, id, recordNiveau);
    }

    /**
     * Ajoute les données d'un niveau dans la sauvegarde
     * @param niveau Le type de niveau
     * @param id Le numéro du niveau
     * @param secondes Le nombre de secondes que le joueur à mis pour finir le niveau
     * @param pieces Le nombre de pièces utilisé
     * @param nbMouvements Le nombre de tours utilisés pour terminer le niveau
     */
    public void addNiveau(TypeDeNiveau niveau, int id, int secondes, int pieces, int nbMouvements) {
        addNiveau(niveau, id, new RecordNiveau(secondes, pieces, nbMouvements));
    }

    /**
     * Retire un niveau de la sauvegarde
     * @param niveau Le type du niveau
     * @param id Le numéro du niveau
     */
    public void retireNiveau(TypeDeNiveau niveau, int id) {
        HashMap<Integer, RecordNiveau> records = data.get(niveau);
        if (records == null) return;
        records.remove(id);
    }

    /**
     * Savoir si un niveau a été complété
     * @param niveau Le type de niveau
     * @param id Le numéro du niveau
     * @return {@code true} si le niveau a été fini, {@code false} sinon
     */
    public boolean isCompleted(TypeDeNiveau niveau, int id) {
        HashMap<Integer, RecordNiveau> records = data.getOrDefault(niveau, new HashMap<>());
        return (records.containsKey(id));
    }

    /**
     * Obtenir les records du niveau
     * @param niveau Le type de niveau
     * @param id Le numéro du niveau
     * @return Les record si le niveau a été terminé, {@code null} sinon
     * @see RecordNiveau
     */
    public RecordNiveau getRecord(TypeDeNiveau niveau, int id) {
        HashMap<Integer, RecordNiveau> records = data.getOrDefault(niveau, new HashMap<>());
        return records.get(id);
    }

    public Parametres getParametres() { return parametres; }

    @Override
    public String toString() { return data.toString(); }

    /**
     * Représente les données d'un niveau dans la sauvegarde
     */
    public static class RecordNiveau {
        public final int secondes, piecesUtilises, nbMouvements;

        /**
         * Crée un nouveau record de niveau
         * @param secondes Le nombre de secondes
         * @param piecesUtilises Le nombre de pièces utilisés
         */
        public RecordNiveau(int secondes, int piecesUtilises, int nbMouvements) {
            this.secondes = secondes;
            this.piecesUtilises = piecesUtilises;
            this.nbMouvements = nbMouvements;
        }

        /**
         * Crée un nouveau record de niveau à partir d'un Json
         * @param data Les données
         */
        public RecordNiveau(JsonObject data) {
            JsonObject record = data.get("record").getAsJsonObject();
            if (record != null) {
                this.secondes = record.get("secondes").getAsInt();
                this.piecesUtilises = record.get("pieces").getAsInt();
                this.nbMouvements = record.get("tours").getAsInt();
            } else {
                secondes = Integer.MAX_VALUE;
                piecesUtilises = Integer.MAX_VALUE;
                nbMouvements = Integer.MAX_VALUE;
            }
        }

        /**
         * Transforme le record en format json
         * @param id Le numéro du niveau
         * @return Le niveau sous format json
         */
        public JsonObject toJson(int id) {
            JsonObject data = new JsonObject();
            data.addProperty("id", id);

            JsonObject record = new JsonObject();
            record.addProperty("secondes", secondes);
            record.addProperty("pieces", piecesUtilises);
            record.addProperty("tours", nbMouvements);

            data.add("record", record);
            return data;
        }

        @Override
        public String toString() {
            return "{secondes=" + secondes + ", piecesUtilises=" + piecesUtilises + ", nbMouvements=" + nbMouvements + "}";
        }
    }

    public static class Parametres {
        private Style style;
        private double volume;

        public Parametres(Style style, double volume) {
            this.style = style;
            this.volume = volume;
        }

        public Style getStyle() { return style; }
        public double getVolume() { return volume; }

        public void setStyle(Style style) { this.style = style; }
        public void setVolume(double volume) { this.volume = volume; }

        public JsonObject toJson() {
            JsonObject data = new JsonObject();
            data.addProperty("style", style.toString());
            data.addProperty("volume", volume);
            return data;
        }

    }
}
