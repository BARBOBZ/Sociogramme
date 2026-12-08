import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonSyntaxException;
import dto.DTOAmitie;
import dto.DTOSociogramme;
import exception.SociogrammeException;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;

public class SauvegardeJson {

    public Sociogramme load(File fichier) {

        try{
            String texte = Files.readString(fichier.toPath());

            DTOSociogramme dto = new Gson().fromJson(texte, DTOSociogramme.class);

            if (dto == null){
                throw new  SociogrammeException("Le fichier est vide.");
            }
            if (dto.personnes == null){
                throw new  SociogrammeException("Le fichier est vide.");
            }

            Sociogramme sociogramme = new Sociogramme();

            for (String personne : dto.personnes) {
                sociogramme.ajouterPersonne(personne);
            }

            if (dto.amities != null){
                for (DTOAmitie amitie : dto.amities) {
                    sociogramme.creerAmitiee(amitie.de, amitie.vers);
                }
            }
            return sociogramme;

        } catch (IOException | JsonSyntaxException e){
            throw new SociogrammeException("Impossible de lire le fichier : "+ e.getMessage());
        }
    }

    public void save(Sociogramme sociogramme, File fichier) {

        DTOSociogramme dto = new DTOSociogramme();
        dto.personnes = new ArrayList<>();
        dto.amities = new ArrayList<>();

        for (Personne personne : sociogramme.getPersonnes()) {
            dto.personnes.add(personne.getNom());

            for (Personne relation : personne.getListeAmis()){
                dto.amities.add(new DTOAmitie(personne.getNom(),relation.getNom()));
            }
        }

        String texte = new GsonBuilder().setPrettyPrinting().create().toJson(dto);

        try {
            Files.writeString(fichier.toPath(), texte);
        } catch (IOException e) {
            throw new SociogrammeException("Impossible d'écrire le fichier : " + e.getMessage());
        }

    }
}
