import exception.NameAlreadyExistsException;
import exception.NameIsEmptyException;
import exception.NotANameException;
import exception.PersonNotFoundException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Sociogramme {

    private static final double COEF_MENEUR = 0.6;

    private List<Personne> personnes = new ArrayList<>();

    void ajouterPersonne(String nom) throws NameIsEmptyException, NotANameException, NameAlreadyExistsException {
        if(nom == null || nom.isBlank()){
            throw new NameIsEmptyException("le nom ne peut pas être vide");
        }
        if(!nom.matches("\\p{L}+(-\\p{L}+)*")){
            throw new NotANameException(nom + " n'est pas un nom valide (lettres uniquement)");
        }
        Personne personne = new Personne(nom);
        if(personnes.contains(personne)){
            throw new NameAlreadyExistsException(nom + " existe déjà");
        }

        personnes.add(personne);
    }

    void supprimerPersonne(String nom) throws PersonNotFoundException {
        Personne personne = trouver(nom);
        if (personne == null) {
            throw new PersonNotFoundException(nom + " n'existe pas");
        }
        for (Personne declarant : new ArrayList<>(personne.getListeAmisDeclare())){
            declarant.retirerAmi(personne);
        }
        for(Personne ami : new ArrayList<>(personne.getListeAmis())){
            personne.retirerAmi(ami);
        }
        personnes.remove(personne);
    }

    void creerAmitiee(String de, String vers) throws PersonNotFoundException {

        Personne p1 = trouver(de);
        Personne p2 = trouver(vers);

        if (p1 == null) {
            throw new PersonNotFoundException(de+" n'existe pas");
        }
        if (p2 == null) {
            throw new PersonNotFoundException(vers+" n'existe pas");
        }

        p1.declarerAmitie(p2);
    }

    void retirerAmitiee(String de, String vers) throws PersonNotFoundException {
        Personne p1 = trouver(de);
        Personne p2 = trouver(vers);

        if (p1 == null) {
            throw new PersonNotFoundException(de+" n'existe pas");
        }
        if (p2 == null) {
            throw new PersonNotFoundException(vers+" n'existe pas");
        }

        p1.retirerAmi(p2);
    }

    List<String> getMeneurs(){

        List<String> noms = new ArrayList<>();
        for (Personne p : meneurs()){
            noms.add(p.getNom());
        }
        return noms;
    }

    // Calcul des meneurs en objets Personne, partagé par getMeneurs et getConseillers
    private List<Personne> meneurs(){

        List<Personne> meneurs = new ArrayList<>();
        int nbPersonnes = personnes.size();

        for (Personne p : personnes){
            int nbChoix = 0;
            for (Personne q : personnes){
                if (q.estAmiDe(p)){
                    nbChoix++;
                }
            }
            if ((double) nbChoix / nbPersonnes >= COEF_MENEUR){
                meneurs.add(p);
            }
        }
        return meneurs;
    }

    List<String> getSolitaires(){

        List<String> solitaires = new ArrayList<>();

        for (Personne p : personnes){
            if (p.getListeAmis().isEmpty() && p.getListeAmisDeclare().isEmpty()){
                solitaires.add(p.getNom());
            }
        }
        return solitaires;
    }

    List<String> getConseillers(){

        List<String> conseillers = new ArrayList<>();
        List<Personne> lesMeneurs = meneurs();

        // On parcourt les personnes dans l'ordre de création : chacune n'est ajoutée qu'une fois,
        // même si plusieurs meneurs l'ont choisie
        for (Personne q : personnes){
            for (Personne meneur : lesMeneurs){
                if (meneur.estAmiDe(q)){
                    conseillers.add(q.getNom());
                    break;
                }
            }
        }
        return conseillers;
    }

    public List<Personne> getPersonnes() {
        return Collections.unmodifiableList(personnes);
    }

    private Personne trouver(String nom) {
        for (Personne p : personnes) {
            if (p.getNom().equals(nom)) {
                return p;
            }
        }
        return null;
    }
}
