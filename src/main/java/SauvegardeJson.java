import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import dto.DTOAmitie;
import dto.DTOSociogramme;
import exception.SociogrammeException;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.HashMap;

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
}
