import exception.SociogrammeException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class SauvegardeJsonTest {

    private SauvegardeJson sauvegardeJson;
    private Sociogramme sociogramme;
    private File fichierTemp;
    private List<String> listePersonnes = new ArrayList<>();
    private Set<String>  amities = new HashSet<>();

    @TempDir
    Path dossierTemporaire;

    @BeforeEach
    void setUp() {
        sauvegardeJson = new SauvegardeJson();

        sociogramme = new Sociogramme();
        sociogramme.ajouterPersonne("Alice");
        sociogramme.ajouterPersonne("Bob");
        sociogramme.ajouterPersonne("Charles");
        sociogramme.creerAmitiee("Alice", "Bob");
        sociogramme.creerAmitiee("Bob", "Alice");
        sociogramme.creerAmitiee("Charles", "Bob");

        fichierTemp = dossierTemporaire.resolve("sociogramme.json").toFile();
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

    @Test
    void save_un_fichier_sauvegarde_les_donnees_du_sociogramme(){
        // 1. Sauvegarder, puis recharger avec le load qui marche déjà
        sauvegardeJson.save(sociogramme, fichierTemp);
        Sociogramme recharge = sauvegardeJson.load(fichierTemp);

        // 2. Transformer le sociogramme rechargé en données faciles à comparer
        for (Personne p : recharge.getPersonnes()){
            listePersonnes.add(p.getNom());
            for (Personne ami : p.getListeAmis()){
                amities.add(p.getNom() + " -> " + ami.getNom());
            }
        }

        assertEquals(List.of("Alice", "Bob", "Charles"), listePersonnes);
        assertEquals(Set.of("Alice -> Bob", "Bob -> Alice", "Charles -> Bob"), amities);
    }
}