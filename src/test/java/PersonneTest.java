import exception.AlreadyFriendException;
import exception.NotFriendException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PersonneTest {

    @Test
    void une_amitie_declaree_renvoie_true(){
        Personne alice = new Personne("Alice");
        Personne bob = new Personne("Bob");

        alice.declarerAmitie(bob);

        assertTrue(alice.estAmiDe(bob));
    }

    @Test
    void une_amitie_ne_peut_pas_etre_declaree_plusieurs_fois(){
        Personne alice = new Personne("Alice");
        Personne bob = new Personne("Bob");

        alice.declarerAmitie(bob);

        assertThrows(AlreadyFriendException.class,
                () -> alice.declarerAmitie(bob)
        );
    }

    @Test
    void une_amitie_retirer_renvoie_true(){
        Personne alice = new Personne("Alice");
        Personne bob = new Personne("Bob");

        alice.declarerAmitie(bob);
        assertTrue(alice.estAmiDe(bob));

        alice.retirerAmi(bob);
        assertFalse(alice.estAmiDe(bob));
    }

    @Test
    void impossible_de_retirer_une_personne_qui_n_est_pas_dans_la_liste_d_ami(){
        Personne alice = new Personne("Alice");
        Personne bob = new Personne("Bob");

        assertThrows(NotFriendException.class,
                () -> alice.retirerAmi(bob)
        );
    }

    @Test
    void supprimer_un_ami_supprime_aussi_sa_relation(){
        Personne alice = new Personne("Alice");
        Personne bob = new Personne("Bob");
        alice.declarerAmitie(bob);
        alice.retirerAmi(bob);

        assertTrue(bob.getListeAmisDeclare().isEmpty());
        assertFalse(bob.estAmiDe(alice));
        assertFalse(alice.estAmiDe(bob));
    }


}