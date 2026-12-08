import exception.SociogrammeException;

import java.io.File;
import java.util.List;

public class Interpreteur {



    private Sociogramme sociogramme;
    private SauvegardeJson sauvegardeJson;

    public Interpreteur(Sociogramme sociogramme) {
        this.sociogramme = sociogramme;
        this.sauvegardeJson = new SauvegardeJson();
    }

    public String executer(String input){
        // Ligne vide (ou seulement des espaces) : rien à faire, rien à afficher
        if(input == null || input.isBlank()){
            return "";
        }
        String[] commande = input.strip().split("\\s+");
        StringBuilder resultat;
        try{
            switch(commande[0].toUpperCase()){
                case "NODE":
                    verifierArguments(commande, 2,"NODE nom");
                    sociogramme.ajouterPersonne(commande[1]);
                    resultat = new StringBuilder("OK : " + commande[1] + " ajouté !");
                    break;
                case "DEL":
                    verifierArguments(commande, 2,"DEL nom");
                    sociogramme.supprimerPersonne(commande[1]);
                    resultat = new StringBuilder("OK : " + commande[1] + " supprimé !");
                    break;
                case "FRIEND":
                    verifierArguments(commande, 3, "FRIEND nom");
                    sociogramme.creerAmitiee(commande[1], commande[2]);
                    resultat = new StringBuilder("OK : " + commande[1] + " et " + commande[2] + " sont amies.");
                    break;
                case "UNFRIEND":
                    verifierArguments(commande, 3, "UNFRIEND nom");
                    sociogramme.retirerAmitiee(commande[1], commande[2]);
                    resultat = new StringBuilder("OK : " + commande[1] + " n'est plus ami avec " + commande[2] + ".");
                    break;
                case "GET":
                    // GET seul : pas de commande[1], on refuse avant de le lire
                    if(commande.length < 2){
                        throw new SociogrammeException("syntaxe attendue : GET LEADERS | LONELY | ADVISERS");
                    }
                    switch(commande[1].toUpperCase()){
                        case "LEADERS":
                            List<String> listeMeneurs = sociogramme.getMeneurs();
                            resultat = new StringBuilder("Liste des leaders : ");
                            resultat.append(String.join(", ", listeMeneurs));
                            break;
                        case "LONELY":
                            List<String> listeSolitaires = sociogramme.getSolitaires();
                            resultat = new StringBuilder("Liste des solitaires : ");
                            resultat.append(String.join(", ", listeSolitaires));
                            break;
                        case "ADVISERS":
                            List<String> listeConseillers = sociogramme.getConseillers();
                            resultat = new StringBuilder("Liste des conseillers : ");
                            resultat.append(String.join(", ", listeConseillers));
                            break;
                        default:
                            resultat = new StringBuilder("ERREUR : commande inconnue : " + commande[1]);
                    }
                    break;
                case "LOAD":
                    verifierArguments(commande, 2, "LOAD pathDuFichier.json");
                    Sociogramme sociogrammeCharge = sauvegardeJson.load(new File(commande[1]));
                    resultat = new StringBuilder("Sociogramme chargé avec succès.");
                    this.setSociogramme(sociogrammeCharge);
                    break;
                default:
                    resultat = new StringBuilder("ERREUR : commande inconnue : " + commande[0]);
            }
        }
        catch(SociogrammeException e){
            resultat = new StringBuilder("ERREUR : " + e.getMessage());
        }

        return resultat.toString();
    }

    private void verifierArguments(String[] commande, int nbArguments,String syntaxe){
        if(commande.length != nbArguments){
            throw new SociogrammeException("syntaxe attendue : " + syntaxe);
        }
    }

    public void setSociogramme(Sociogramme sociogramme) {
        this.sociogramme = sociogramme;
    }

    public Sociogramme getSociogramme() {
        return sociogramme;
    }
}
