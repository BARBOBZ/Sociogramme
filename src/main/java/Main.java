import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Scanner;


public class Main {

    public static void main(String[] args) throws IOException {
        Interpreteur interpreteur = new Interpreteur(new Sociogramme());

        if(args.length > 0){
            executerFichier(interpreteur, Path.of(args[0]));
        } else {
            repl(interpreteur);
        }
    }

    private static void executerFichier(Interpreteur interpreteur, Path fichier) throws IOException {
        for(String ligne : Files.readAllLines(fichier, StandardCharsets.UTF_8)){
            afficher(interpreteur.executer(ligne));
        }
    }

    private static void repl(Interpreteur interpreteur){
        Scanner clavier = new Scanner(System.in, StandardCharsets.UTF_8);
        System.out.println("Sociogramme - tapez EXIT pour quitter");
        while (true) {
            System.out.print("> ");
            if (!clavier.hasNextLine()) {
                break; // fin de l'entrée (Ctrl+D / Ctrl+Z)
            }
            String ligne = clavier.nextLine();
            if (ligne.strip().equalsIgnoreCase("EXIT")) {
                break;
            }
            afficher(interpreteur.executer(ligne));
        }
    }

    // Le Main est le seul à afficher : l'interpréteur se contente de renvoyer le message
    private static void afficher(String message){
        if(!message.isEmpty()){
            System.out.println(message);
        }
    }
}
