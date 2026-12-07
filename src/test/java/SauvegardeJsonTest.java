import exception.SociogrammeException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.nio.file.Path;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class SauvegardeJsonTest {

    private SauvegardeJson sauvegardeJson;
    private List<String> listePersonnes = new ArrayList<>();
    private Set<String>  amities = new HashSet<>();

    @BeforeEach
    void setUp() {
        sauvegardeJson = new SauvegardeJson();
    }

    @Test
    void load_recupere_toutes_les_personnes(){
        Sociogramme s = sauvegardeJson.load(Path.of("src/test/resources/sociogrammeNode_Test.json").toFile());
        assertEquals(3,s.getPersonnes().size());

        for (Personne p : s.getPersonnes()){
            listePersonnes.add(p.getNom());
        }
        assertEquals(List.of("Alice","Bob","Charles"),listePersonnes);
    }

    @Test
    void load_recupere_toutes_les_amities(){
        Sociogramme s = sauvegardeJson.load(Path.of("src/test/resources/sociogrammeAmities_Test.json").toFile());

        for (Personne p : s.getPersonnes()){
            for (Personne q : s.getPersonnes()){
                if (p.estAmiDe(q)){
                    amities.add(p.getNom() + " -> " + q.getNom());
                }
            }
        }
        assertEquals(Set.of("Alice -> Bob", "Charles -> Alice"), amities);
    }

    @Test
    void load_un_json_mal_forme_lance_une_SociogrammeException(){
        File fichier = Path.of("src/test/resources/sociogrammeMalForme_Test.json").toFile();
        assertThrows(SociogrammeException.class, () -> sauvegardeJson.load(fichier));
    }

    @Test
    void load_un_json_sans_cle_personnes_lance_une_SociogrammeException(){
        File fichier = Path.of("src/test/resources/sociogrammeSansPersonnes_Test.json").toFile();
        assertThrows(SociogrammeException.class, () -> sauvegardeJson.load(fichier));
    }

    @Test
    void load_un_fichier_vide_lance_une_SociogrammeException(){
        File fichier = Path.of("src/test/resources/sociogrammeVide_Test.json").toFile();
        assertThrows(SociogrammeException.class, () -> sauvegardeJson.load(fichier));
    }
}