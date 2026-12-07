import exception.*;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SociogrammeTest {

    @Test
    void impossible_de_creer_une_personne_qui_existe_deja() {
        Sociogramme sociogramme = new Sociogramme();
        sociogramme.ajouterPersonne("Alice");

        assertThrows(NameAlreadyExistsException.class, () -> {
            sociogramme.ajouterPersonne("Alice");
        });
    }

    @Test
    void impossible_d_ajouter_une_personne_sans_nom(){
        Sociogramme sociogramme = new Sociogramme();

        assertThrows(NameIsEmptyException.class, () -> {
            sociogramme.ajouterPersonne("");
        });
    }

    @Test
    void impossible_d_ajouter_une_personne_avec_des_chiffres(){
        Sociogramme sociogramme = new Sociogramme();

        assertThrows(NotANameException.class, () -> {
            sociogramme.ajouterPersonne("Alice3");
        });
    }

    @Test
    void impossible_d_ajouter_une_personne_avec_des_symbols(){
        Sociogramme sociogramme = new Sociogramme();

        assertThrows(NotANameException.class, () -> {
            sociogramme.ajouterPersonne("Al!ce");
        });
    }

    @Test
    void impossible_d_ajouter_une_personne_avec_un_nom_null(){
        Sociogramme sociogramme = new Sociogramme();

        assertThrows(NameIsEmptyException.class, () -> {
            sociogramme.ajouterPersonne(null);
        });
    }

    @Test
    void impossible_d_ajouter_une_personne_avec_un_nom_fait_d_espaces(){
        Sociogramme sociogramme = new Sociogramme();

        assertThrows(NameIsEmptyException.class, () -> {
            sociogramme.ajouterPersonne("   ");
        });
    }

    @Test
    void impossible_d_ajouter_une_personne_avec_un_tiret_mal_place(){
        Sociogramme sociogramme = new Sociogramme();

        assertThrows(NotANameException.class, () -> {
            sociogramme.ajouterPersonne("-Alice");
        });
    }

    @Test
    void possible_d_ajouter_une_personne_avec_des_accents(){
        Sociogramme sociogramme = new Sociogramme();

        assertDoesNotThrow(() -> {
            sociogramme.ajouterPersonne("Inès");
        });
    }

    @Test
    void possible_d_ajouter_une_personne_avec_un_nom_compose(){
        Sociogramme sociogramme = new Sociogramme();

        assertDoesNotThrow(() -> {
            sociogramme.ajouterPersonne("Jean-Pierre");
        });
    }

    @Test
    void possible_de_supprimer_une_personne_presente_dans_la_liste(){
        Sociogramme sociogramme = new Sociogramme();

        sociogramme.ajouterPersonne("Alice");
        assertEquals(1,sociogramme.getPersonnes().size());

        sociogramme.supprimerPersonne("Alice");
        assertEquals(0,sociogramme.getPersonnes().size());
    }

    @Test
    void impossible_de_supprimer_une_personne_pas_dans_la_liste(){
        Sociogramme sociogramme = new Sociogramme();

        assertThrows(PersonNotFoundException.class, () -> {
            sociogramme.supprimerPersonne("Alice");
        });
    }

    @Test
    void possible_de_creer_une_amitiee_entre_deux_personnes(){
        Sociogramme sociogramme = new Sociogramme();

        sociogramme.ajouterPersonne("Alice");
        sociogramme.ajouterPersonne("Bob");

        sociogramme.creerAmitiee("Alice", "Bob");
        assertEquals(2,sociogramme.getPersonnes().size());
    }

    @Test
    void impossible_de_creer_une_amitiee_avec_une_personne_qui_n_existe_pas(){
        Sociogramme sociogramme = new Sociogramme();

        sociogramme.ajouterPersonne("Alice");

        assertThrows(PersonNotFoundException.class, () -> {
            sociogramme.creerAmitiee("Alice","Bob");
        });
    }

    @Test
    void impossible_de_creer_une_amitiee_avec_soi_meme(){
        Sociogramme sociogramme = new Sociogramme();

        sociogramme.ajouterPersonne("Alice");

        assertThrows(SelfFriendshipException.class, () -> {
            sociogramme.creerAmitiee("Alice","Alice");
        });
    }

    @Test
    void detecter_les_meneurs_fonctionne(){
        Sociogramme sociogramme = new Sociogramme();

        sociogramme.ajouterPersonne("Alice");
        sociogramme.ajouterPersonne("Bob");
        sociogramme.ajouterPersonne("Charles");

        sociogramme.creerAmitiee("Alice", "Charles");
        sociogramme.creerAmitiee("Bob", "Charles");

        assertEquals(List.of("Charles"),sociogramme.getMeneurs());
    }

    @Test
    void detecter_les_solitaires_fonctionne(){
        Sociogramme sociogramme = new Sociogramme();

        sociogramme.ajouterPersonne("Alice");
        sociogramme.ajouterPersonne("Bob");
        sociogramme.ajouterPersonne("Charles");
        sociogramme.ajouterPersonne("David");

        sociogramme.creerAmitiee("Alice", "Bob");

        assertEquals(List.of("Charles","David"),sociogramme.getSolitaires());
    }

    // Alice -> Bob : on supprime celle qui a déclaré l'amitié
    @Test
    void supprimer_le_declarant_rend_l_ami_solitaire(){
        Sociogramme sociogramme = new Sociogramme();
        sociogramme.ajouterPersonne("Alice");
        sociogramme.ajouterPersonne("Bob");
        sociogramme.creerAmitiee("Alice", "Bob");
        sociogramme.supprimerPersonne("Alice");

        assertEquals(List.of("Bob"),sociogramme.getSolitaires());
    }

    // Alice -> Bob : on supprime celui qui a été déclaré ami
    @Test
    void supprimer_l_ami_rend_le_declarant_solitaire(){
        Sociogramme sociogramme = new Sociogramme();
        sociogramme.ajouterPersonne("Alice");
        sociogramme.ajouterPersonne("Bob");
        sociogramme.creerAmitiee("Alice", "Bob");
        sociogramme.supprimerPersonne("Bob");

        assertEquals(List.of("Alice"),sociogramme.getSolitaires());
    }

    @Test
    void detecter_les_conseillers_fonctionnent(){
        Sociogramme sociogramme = new Sociogramme();
        sociogramme.ajouterPersonne("Alice");
        sociogramme.ajouterPersonne("Bob");
        sociogramme.ajouterPersonne("Charles");
        sociogramme.ajouterPersonne("David");
        sociogramme.ajouterPersonne("Elodie");

        sociogramme.creerAmitiee("Alice", "Bob");
        sociogramme.creerAmitiee("Charles", "Bob");
        sociogramme.creerAmitiee("David", "Bob");
        sociogramme.creerAmitiee("Bob", "Elodie");

        assertEquals(List.of("Elodie"),sociogramme.getConseillers());
    }
}