import exception.AlreadyFriendException;
import exception.NotFriendException;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public class Personne {
    private final String nom;

    private final Set<Personne> listeAmis = new HashSet<>();
    private final Set<Personne> listeAmisDeclare = new HashSet<>();

    public Personne(String nom) {
        this.nom = nom;
    }

    public String getNom() {
        return nom;
    }

    // Deux personnes sont égales si elles ont le même nom (inv OCL nomsUniques)
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Personne)) return false;
        Personne autre = (Personne) o;
        return nom.equals(autre.nom);
    }

    // Doit rester cohérent avec equals : même nom => même hashCode (indispensable pour HashSet / HashMap)
    @Override
    public int hashCode() {
        return Objects.hash(nom);
    }

    public boolean estAmiDe(Personne p) {
        return listeAmis.contains(p);
    }

    public void declarerAmitie(Personne p) throws AlreadyFriendException {
        if (listeAmis.contains(p)) {
            throw new AlreadyFriendException(this.nom + " et " + p.nom + " sont déja amis !");
        }
        listeAmis.add(p);
        p.listeAmisDeclare.add(this);
    }

    public void retirerAmi(Personne p) {
        if (!listeAmis.contains(p)) {
            throw new NotFriendException(this.nom + " et " + p.nom + " ne sont pas amis !");
        }
        listeAmis.remove(p);
        p.listeAmisDeclare.remove(this);
    }

    public Set<Personne> getListeAmis() {
        return listeAmis;
    }

    public Set<Personne> getListeAmisDeclare() {
        return listeAmisDeclare;
    }

}
