package niveau;

import aides.RechercheSolution;
import cases.ObjectifType;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import pieces.Piece;
import utilitaire.Coordonnees;
import utilitaire.Utilitaires;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.util.*;

public class SystemeNiveau implements Runnable {
    private static List<Level> niveaux = new ArrayList<>();
    private RechercheSolution rechercheSolution;
    private List<RechercheSolution.Etat> sol;
    private static Level niveauAleatoire;

    public SystemeNiveau(){
        niveauAleatoire = generationAleatoire();
    }

    /**
     * Permet de lire les fichiers JSON de stockage des niveaux et de les charger
     * @param n Indique le numero du niveau à charger
     * @return Le niveau chargé
     */
    public static Level lecture(int n, TypeDeNiveau typeDeNiveau) {
        if(n==1000) {
            return niveauAleatoire; 
        }
        try (FileReader reader = new FileReader(SystemeNiveau.class.getResource(typeDeNiveau.cheminNiveau + "niveau" + n + ".json").getFile())) {
            JsonObject racine = JsonParser.parseReader(reader).getAsJsonObject();
            Level level = new Level(racine.get("numero").getAsString(), n,  typeDeNiveau);
            Map<Piece, Integer> nbr = new HashMap<>();
            if(racine.has("pieces_dispo")){
                if(racine.get("pieces_dispo").isJsonArray()){
                    JsonArray piecesArray = racine.getAsJsonArray("pieces_dispo");
                    for(JsonElement pieceElement : piecesArray){
                        String pieceNom = pieceElement.getAsString();
                        try {
                            Piece piece = Piece.valueOf(pieceNom);
                            nbr.put(piece, 1);
                        } catch (Exception e) {
                            System.err.println("Erreur : " + e.getMessage());
                        }
                    }
                }
                else if(racine.get("pieces_dispo").isJsonObject()){
                    JsonObject pieceObject = racine.getAsJsonObject("pieces_dispo");
                    for(Map.Entry<String, JsonElement> entry : pieceObject.entrySet()){
                        String pieceNom = entry.getKey();
                        int quantite = entry.getValue().getAsInt();
                        try {
                            Piece piece = Piece.valueOf(pieceNom);
                            nbr.put(piece, quantite);
                        } catch (Exception e) {
                            System.err.println("Erreur : " + e.getMessage());
                        }
                    }
                }
            }else{
                for(Piece piece : Piece.values()){
                    nbr.put(piece, 1);
                }
            }
            level.initNbrPiecesPossibles(nbr);
            if(racine.has("pieces_limite")){
                int piecesLimite = racine.get("pieces_limite").getAsInt();
                level.setLimitePieces(piecesLimite);
            }
            for (JsonElement etageElement : racine.getAsJsonArray("etages")) {
                JsonObject blocEtage = etageElement.getAsJsonObject();
                int index = blocEtage.get("index").getAsInt();
                int taillePlateau = blocEtage.get("taille_plateau").getAsInt();
                Etage etage = new Etage(index, taillePlateau);

                JsonObject objectifsNode = blocEtage.getAsJsonObject("objectifs");
                for (ObjectifType o : ObjectifType.values()) {
                    JsonElement objectifElement = objectifsNode.get(o.name());
                    if (objectifElement != null) {
                        JsonObject objectif = objectifElement.getAsJsonObject();
                        Coordonnees coords = new Coordonnees(objectif.get("y").getAsInt()-1, objectif.get("x").getAsString().charAt(0));
                        if (o == ObjectifType.ESCALIER) {
                            etage.ajouterEscalier(coords);
                        }
                        etage.getPlateau().ajouterObjectif(o, coords);
                    }
                }
                if(blocEtage.has("fosses")){
                    JsonArray fosseJsonArray = blocEtage.getAsJsonArray("fosses");
                    for(JsonElement fosseElement : fosseJsonArray){
                        JsonObject fosse = fosseElement.getAsJsonObject();
                        Coordonnees coords = new Coordonnees(fosse.get("y").getAsInt()-1, fosse.get("x").getAsString().charAt(0));
                        etage.getPlateau().ajouterFosse(coords);
                    }
                }
                level.ajouterEtage(etage);
            }
            level.creationAide();
            return level;
        } catch (IOException e) {
            System.err.println("Erreur : " + e.getMessage());
            return null;
        }
    }

    /**
     * Charge les niveaux sans générer d'exceptions
     * @return La liste des niveaux chargés
     */
    public static List<Level> safeChargementNiveaux(TypeDeNiveau typeDeNiveau) {
        try {
            niveaux = chargeNiveaux(typeDeNiveau);
        } catch (IOException e) {
            System.err.println("Erreur : " + e.getMessage());
        }
        return niveaux;
    }

    /**
     * Permet la recherche de fichier et l'ajout à la liste de niveaux
     * @throws FileNotFoundException Erreur si le dossier n'est pas présent/Si les noms de fichiers ne sont pas conformes
     */
    private static List<Level> chargeNiveaux(TypeDeNiveau typeDeNiveau) throws IOException {
        List<Level> lvls = new ArrayList<>();
        File niveauDirectory = new File(SystemeNiveau.class.getResource(typeDeNiveau.cheminNiveau).getFile());
        if(!niveauDirectory.exists() || !niveauDirectory.isDirectory()){
            throw new FileNotFoundException("Dossier de" + typeDeNiveau.cheminNiveau + "inexistant");
        }

        File[] files = niveauDirectory.listFiles((dir, name) -> name.toLowerCase().matches("niveau[0-9]+\\.json"));
        if(files == null || files.length == 0){
            return lvls;
        }

        Arrays.sort(files, new Comparator<>() {
            @Override
            public int compare(File f1, File f2) {
                int n1 = numeroNiveau(f1.getName());
                int n2 = numeroNiveau(f2.getName());
                return n1 - n2;
            }

            private int numeroNiveau(String nom) {
                String num = nom.replaceAll("[^0-9]", "");
                return num.isEmpty() ? 0 : Integer.parseInt(num);
            }
        });

        for(File file : files){
            try{
                String numeroNiveau = file.getName().replaceAll("[^0-9]", "");
                String nomNiveau = typeDeNiveau.nomNiveau + numeroNiveau;
                lvls.add(new Level(nomNiveau,Integer.valueOf(numeroNiveau), typeDeNiveau));
            } catch (Exception e){
                System.err.println("Erreur : "+e.getMessage());
            }
        }

        return lvls;
    }

    public Level generationAleatoire(){
        Level niveau = new Level("aléatoire", 1000, TypeDeNiveau.ALEATOIRE);
        Etage etage = new Etage(0, 12);
        Random random = new Random();
        for (ObjectifType o : ObjectifType.values()){
            if(o==ObjectifType.ESCALIER) continue;
            Coordonnees coord = new Coordonnees(random.nextInt(12), random.nextInt(12));
            while (!etage.getPlateau().piecePosable(coord, false) || etage.getPlateau().objectifAdjacent(coord)) {
                coord = new Coordonnees(random.nextInt(12), random.nextInt(12));
            }
            etage.getPlateau().ajouterObjectif(o, coord);
        }
        Map<Piece, Integer> nbr = new HashMap<>();
        for(Piece piece : Piece.values()){
            nbr.put(piece, 10);
        }
        niveau.initNbrPiecesPossibles(nbr);
        niveau.ajouterEtage(etage);
        niveau.creationAide();
        rechercheSolution = new RechercheSolution(niveau);
        rechercheSolution.addListener(this);
        niveau.setAllowPlacement(false);
        return niveau;
    }

    /**
     * Récupère la liste des niveaux
     * @return La liste des niveaux
     */
    public static List<Level> getNiveaux() {
        return niveaux;
    }

    @Override
    public void run() {
        sol = rechercheSolution.getFirstSol();
        if(sol==null) {
            niveauAleatoire = generationAleatoire();
        }
        else {
            Map<Piece, Integer> nbr = new HashMap<>();
            for (RechercheSolution.Etat e : sol) {
                int quantite = nbr.getOrDefault(e.piece, 0);
                nbr.put(e.piece,quantite+1);
            }        
            niveauAleatoire.initNbrPiecesPossibles(nbr);
            Utilitaires.runLater(200, () -> {
                if(niveauAleatoire.getEtageActuel().getPlateau().getPlateauControl()!=null) {
                    niveauAleatoire.getEtageActuel().getPlateau().getPlateauView().update();
                    niveauAleatoire.getEtageActuel().getPlateau().getPlateauControl().creationButtonPiece();
                }
                niveauAleatoire.setAllowPlacement(true);
            }
            );
            niveauAleatoire.getEtageActuel().getPlateau().resetVisualisation();
        }
    }
}
