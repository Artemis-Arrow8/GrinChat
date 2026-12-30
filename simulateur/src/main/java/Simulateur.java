
import java.io.*;
import java.net.*;
import java.util.*;

// Classe principale du simulateur réseau
public class Simulateur {

    // Point de départ du programme
    public static void main(String[] args) {

        // Vérifier que l'utilisateur a fourni les 6 paramètres nécessaires
        if (args.length != 6) {
            System.out.println("Utilisation : java Simulateur portEcoute hoteCible portCible retardMax tauxReordre tauxDuplication");
            return;
        }

        // Récupérer les paramètres fournis au lancement du programme
        int portEcoute = Integer.parseInt(args[0]);
        String hoteCible = args[1];
        int portCible = Integer.parseInt(args[2]);
        int retardMax = Integer.parseInt(args[3]);
        double tauxReordre = Double.parseDouble(args[4]);
        double tauxDuplication = Double.parseDouble(args[5]);

        // Afficher la configuration utilisée
        System.out.println("Configuration du simulateur :");
        System.out.println("Port d'écoute : " + portEcoute);
        System.out.println("Hôte cible : " + hoteCible);
        System.out.println("Port cible : " + portCible);
        System.out.println("Retard maximal : " + retardMax);
        System.out.println("Taux de réordonnancement : " + tauxReordre);
        System.out.println("Taux de duplication : " + tauxDuplication);

        // Démarrer le serveur du simulateur
        demarrerServeur(portEcoute, hoteCible, portCible,
                retardMax, tauxReordre, tauxDuplication);
    }

    // Démarrer le serveur qui reçoit les connexions des clients
    public static void demarrerServeur(int portEcoute, String hoteCible,
                                       int portCible, int retardMax,
                                       double tauxReordre,
                                       double tauxDuplication) {

        // Créer un serveur TCP qui écoute sur le port choisi
        try (ServerSocket serveur = new ServerSocket(portEcoute)) {

            System.out.println("Simulateur en écoute sur le port " + portEcoute);

            // Attendre continuellement les connexions des clients
            while (true) {

                // Accepter la connexion d'un client
                Socket client = serveur.accept();

                System.out.println("Un client est connecté : "
                        + client.getInetAddress());

                // Créer un nouveau thread pour traiter ce client
                new Thread(() -> traiterClient(
                        client, hoteCible, portCible,
                        retardMax, tauxReordre, tauxDuplication
                )).start();
            }

        } catch (IOException e) {
            System.out.println("Erreur du serveur : " + e.getMessage());
        }
    }

    // Traiter le message envoyé par un client
    private static void traiterClient(Socket client, String hoteCible,
                                      int portCible, int retardMax,
                                      double tauxReordre,
                                      double tauxDuplication) {

        try {
            // Créer un lecteur pour récupérer le message envoyé
            BufferedReader lecteur = new BufferedReader(
                    new InputStreamReader(client.getInputStream())
            );

            // Lire une ligne de message reçue
            String message = lecteur.readLine();

            // Vérifier si aucun message n'a été reçu
            if (message == null) {
                return;
            }

            // Afficher le message reçu
            System.out.println("Message reçu : " + message);

            // Créer un générateur de nombres aléatoires
            Random aleatoire = new Random();

            // Choisir un retard aléatoire entre 0 et retardMax
            int retard = aleatoire.nextInt(retardMax + 1);

            // Vérifier si le message doit subir un réordonnancement
            if (aleatoire.nextDouble() < tauxReordre) {

                // Choisir un autre retard aléatoire sans dépasser retardMax
                retard = aleatoire.nextInt(retardMax + 1);

                System.out.println("Réordonnancement appliqué !");
            }

            // Afficher le retard choisi
            System.out.println("Retard choisi : " + retard + " millisecondes");

            // Mettre le thread en pause pendant le retard choisi
            Thread.sleep(retard);

            // Envoyer le message au destinataire
            transmettre(hoteCible, portCible, message);

            System.out.println("Message transmis : " + message);

            // Vérifier si le message doit être dupliqué
            if (aleatoire.nextDouble() < tauxDuplication) {

                // Envoyer une deuxième fois le même message
                transmettre(hoteCible, portCible, message);

                System.out.println("Message dupliqué : " + message);
            }

        } catch (IOException e) {
            System.out.println("Erreur de communication : " + e.getMessage());

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("Traitement interrompu.");

        } finally {
            // Fermer la connexion avec le client après le traitement
            try {
                client.close();
            } catch (IOException e) {
                System.out.println("Erreur de fermeture : " + e.getMessage());
            }
        }
    }

    // Transmettre le message au destinataire par TCP
    private static void transmettre(String hoteCible, int portCible,
                                    String message) throws IOException {

        // Ouvrir une connexion TCP vers le destinataire
        try (Socket cible = new Socket(hoteCible, portCible);

             // Préparer l'envoi du message
             PrintWriter redacteur = new PrintWriter(
                     cible.getOutputStream(), true)) {

            // Envoyer le message suivi d'un retour à la ligne
            redacteur.println(message);
        }
    }
}
