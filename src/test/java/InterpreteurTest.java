import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class InterpreteurTest {

    private Sociogramme sociogramme;
    private Interpreteur interpreteur;

    @TempDir
    Path dossierTemporaire;

    @BeforeEach
    void setUp() {
        sociogramme = new Sociogramme();
        interpreteur = new Interpreteur(sociogramme);
    }

    @Test
    void ligne_vide_ne_renvoie_rien(){
        String resultat = interpreteur.executer("");
        assertEquals("", resultat);
    }

    @Test
    void ligne_faite_d_espaces_ne_renvoie_rien(){
        String resultat = interpreteur.executer("   ");
        assertEquals("", resultat);
    }

    @Test
    void NODE_sans_nom_renvoie_ERREUR(){
        String resultat = interpreteur.executer("NODE");
        assertEquals("ERREUR : syntaxe attendue : NODE nom", resultat);
    }

    @Test
    void NODE_avec_deux_noms_renvoie_ERREUR_et_n_ajoute_personne(){
        String resultat = interpreteur.executer("NODE Alice Bob");
        assertEquals("ERREUR : syntaxe attendue : NODE nom", resultat);
        assertEquals(0, sociogramme.getPersonnes().size());
    }

    @Test
    void DEL_sans_nom_renvoie_ERREUR(){
        String resultat = interpreteur.executer("DEL");
        assertEquals("ERREUR : syntaxe attendue : DEL nom", resultat);
    }

    @Test
    void commande_inconnue_renvoie_ERREUR(){
        String resultat = interpreteur.executer("ADD Alice");
        assertEquals("ERREUR : commande inconnue : ADD", resultat);
    }

    @Test
    void commande_en_minuscules_est_acceptee(){
        String resultat = interpreteur.executer("node Alice");
        assertEquals("OK : Alice ajouté !", resultat);
        assertEquals("Alice", sociogramme.getPersonnes().getFirst().getNom());
    }

    // ---------- NODE ----------

    @Test
    void NODE_ajoute_une_personne(){
        String resultat = interpreteur.executer("NODE Alice");
        assertEquals(1, sociogramme.getPersonnes().size());
        assertEquals("Alice", sociogramme.getPersonnes().getFirst().getNom());
        assertEquals("OK : Alice ajouté !", resultat);
    }

    @Test
    void ajoute_une_personne_existante_renvoie_ERREUR(){
        interpreteur.executer("NODE Alice");
        String resultat = interpreteur.executer("NODE Alice");
        assertEquals("ERREUR : Alice existe déjà", resultat);
        assertEquals(1, sociogramme.getPersonnes().size());
    }

    @Test
    void NODE_avec_nom_invalide_renvoie_ERREUR(){
        String resultat = interpreteur.executer("NODE Alice3");
        assertTrue(resultat.startsWith("ERREUR : Alice3"));
        assertEquals(0, sociogramme.getPersonnes().size());
    }

    // ---------- DEL ----------

    @Test
    void DEL_supprime_une_personne(){
        sociogramme.ajouterPersonne("Alice");
        String resultat = interpreteur.executer("DEL Alice");
        assertEquals(0, sociogramme.getPersonnes().size());
        assertEquals("OK : Alice supprimé !", resultat);
    }

    @Test
    void DEL_personne_inexistante_renvoie_ERREUR(){
        String resultat = interpreteur.executer("DEL Bob");
        assertEquals("ERREUR : Bob n'existe pas", resultat);
    }

    @Test
    void FRIEND_deux_personnes_existante_renvoie_OK(){
        sociogramme.ajouterPersonne("Bob");
        sociogramme.ajouterPersonne("Alice");
        String resultat = interpreteur.executer("FRIEND Bob Alice");
        assertEquals("OK : Bob et Alice sont amies.", resultat);
    }

    @Test
    void UNFRIEND_deux_personnes_deja_amis_renvoie_OK(){
        sociogramme.ajouterPersonne("Bob");
        sociogramme.ajouterPersonne("Alice");
        interpreteur.executer("FRIEND Bob Alice");
        String resultat = interpreteur.executer("UNFRIEND Bob Alice");
        assertEquals("OK : Bob n'est plus ami avec Alice.", resultat);
    }

    @Test
    void UNFRIEND_une_amitie_qui_n_existe_pas_renvoie_une_erreur(){
        sociogramme.ajouterPersonne("Bob");
        sociogramme.ajouterPersonne("Alice");
        String resultat = interpreteur.executer("UNFRIEND Bob Alice");
        assertTrue(resultat.startsWith("ERREUR"));
    }

    @Test
    void GET_LEADERS_donne_une_liste_de_String(){
        sociogramme.ajouterPersonne("Alice");
        sociogramme.ajouterPersonne("Bob");
        sociogramme.ajouterPersonne("Charles");
        interpreteur.executer("FRIEND Alice Charles");
        interpreteur.executer("FRIEND Bob Charles");
        String resultat = interpreteur.executer("GET LEADERS");
        assertEquals("Liste des leaders : Charles", resultat);
    }

    @Test
    void GET_LONELY_donne_une_liste_de_String(){
        sociogramme.ajouterPersonne("Alice");
        sociogramme.ajouterPersonne("Bob");
        sociogramme.ajouterPersonne("Charles");
        sociogramme.ajouterPersonne("David");

        interpreteur.executer("FRIEND Alice Bob");
        String resultat = interpreteur.executer("GET LONELY");
        assertEquals("Liste des solitaires : Charles, David", resultat);
    }

    @Test
    void GET_ADVISERS_donne_une_liste_de_String(){
        sociogramme.ajouterPersonne("Alice");
        sociogramme.ajouterPersonne("Bob");
        sociogramme.ajouterPersonne("Charles");
        sociogramme.ajouterPersonne("David");
        sociogramme.ajouterPersonne("Elodie");

        interpreteur.executer("FRIEND Alice Bob");
        interpreteur.executer("FRIEND Charles Bob");
        interpreteur.executer("FRIEND David Bob");
        interpreteur.executer("FRIEND Bob Elodie");

        String resultat = interpreteur.executer("GET ADVISERS");
        assertEquals("Liste des conseillers : Elodie", resultat);
    }

    @Test
    void LOAD_recharge_un_sociogramme_depuis_un_fichier_json(){
        String resultat = interpreteur.executer("LOAD src/test/resources/sociogrammeComplet_Test.json");
        assertEquals("Sociogramme chargé avec succès.", resultat);
    }

    @Test
    void LOAD_ecrase_l_ancien_sociogramme(){
        interpreteur.executer("NODE Alice");
        interpreteur.executer("NODE Zoe");
        assertEquals(2, sociogramme.getPersonnes().size());
        assertEquals("Alice", sociogramme.getPersonnes().getFirst().getNom());

        interpreteur.executer("LOAD src/test/resources/sociogrammeComplet_Test.json");
        assertEquals(5,interpreteur.getSociogramme().getPersonnes().size());
        assertFalse(interpreteur.getSociogramme().getPersonnes().contains(new Personne("Zoe")));
    }

    @Test
    void SAVE_enregistre_le_sociogramme_avec_les_bonnes_donnees(){

        String chemin = dossierTemporaire.resolve("test.json").toString();

        interpreteur.executer("NODE Alice");
        interpreteur.executer("NODE Bob");
        interpreteur.executer("NODE Charles");
        interpreteur.executer("NODE David");
        interpreteur.executer("FRIEND Alice Bob");
        interpreteur.executer("FRIEND Bob Alice");
        interpreteur.executer("FRIEND Alice Charles");

        String resultat = interpreteur.executer("SAVE " + chemin);

        assertEquals("Fichier sauvegarder avec succès.", resultat);

    }
}
