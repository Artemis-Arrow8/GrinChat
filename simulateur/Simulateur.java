
import java.io.*;
import java.net.*;
import java.util.*;

public class Simulateur {

    public static void main(String[] args) {

        if (args.length != 6) {
            System.out.println("Utilisation : java Simulateur portEcoute hoteCible portCible retardMax tauxReordre tauxDuplication");
            return;
        }

        int portEcoute = Integer.parseInt(args[0]);
        String hoteCible = args[1];
        int portCible = Integer.parseInt(args[2]);
        int retardMax = Integer.parseInt(args[3]);
        double tauxReordre = Double.parseDouble(args[4]);
        double tauxDuplication = Double.parseDouble(args[5]);

        System.out.println("Configuration du simulateur :");
        System.out.println("Port d'écoute : " + portEcoute);
        System.out.println("Hôte cible : " + hoteCible);
        System.out.println("Port cible : " + portCible);
        System.out.println("Retard maximal : " + retardMax);
        System.out.println("Taux de réordonnancement : " + tauxReordre);
        System.out.println("Taux de duplication : " + tauxDuplication);

        demarrerServeur(portEcoute, hoteCible, portCible,
                retardMax, tauxReordre, tauxDuplication);
    }

    public static void demarrerServeur(int portEcoute, String hoteCible,
                                       int portCible, int retardMax,
                                       double tauxReordre,
                                       double tauxDuplication) {

        try (ServerSocket serveur = new ServerSocket(portEcoute)) {

            System.out.println("Simulateur en écoute sur le port " + portEcoute);

            while (true) {

                Socket client = serveur.accept();

                System.out.println("Un client est connecté : "
                        + client.getInetAddress());

                new Thread(() -> traiterClient(
                        client, hoteCible, portCible,
                        retardMax, tauxReordre, tauxDuplication
                )).start();
            }

        } catch (IOException e) {
            System.out.println("Erreur du serveur : " + e.getMessage());
        }
    }

    private static void traiterClient(Socket client, String hoteCible,
                                      int portCible, int retardMax,
                                      double tauxReordre,
                                      double tauxDuplication) {

        try {
            BufferedReader lecteur = new BufferedReader(
                    new InputStreamReader(client.getInputStream())
            );

            String message = lecteur.readLine();

            if (message == null) {
                return;
            }

            System.out.println("Message reçu : " + message);

            Random aleatoire = new Random();

            int retard = aleatoire.nextInt(retardMax + 1);

            if (aleatoire.nextDouble() < tauxReordre) {
                retard += retardMax;
                System.out.println("Réordonnancement appliqué !");
            }

            System.out.println("Retard choisi : " + retard + " millisecondes");

            Thread.sleep(retard);

            transmettre(hoteCible, portCible, message);

            System.out.println("Message transmis : " + message);

            if (aleatoire.nextDouble() < tauxDuplication) {

                transmettre(hoteCible, portCible, message);

                System.out.println("Message dupliqué : " + message);
            }

        } catch (IOException e) {
            System.out.println("Erreur de communication : " + e.getMessage());

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("Traitement interrompu.");

        } finally {
            try {
                client.close();
            } catch (IOException e) {
                System.out.println("Erreur de fermeture : " + e.getMessage());
            }
        }
    }

    private static void transmettre(String hoteCible, int portCible,
                                    String message) throws IOException {

        try (Socket cible = new Socket(hoteCible, portCible);
             PrintWriter redacteur = new PrintWriter(
                     cible.getOutputStream(), true)) {

            redacteur.println(message);
        }
    }
}
