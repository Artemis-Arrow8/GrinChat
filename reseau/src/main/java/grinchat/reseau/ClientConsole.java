package grinchat.reseau;

import grinchat.commun.Annuaire;
import grinchat.commun.Message;
import grinchat.commun.TypeMessage;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.Scanner;
import java.util.UUID;

/**
 * Client console de l'application GrinChat.
 *
 * Cette classe permet à un utilisateur de se connecter
 * au serveur d'annuaire RMI et de communiquer avec les
 * autres utilisateurs grâce au transport TCP.
 *
 * Commandes disponibles :
 * /msg pseudo message : envoyer un message privé
 * /all message        : diffuser un message au groupe
 * /membres            : afficher les membres du groupe
 * /aide               : afficher les commandes disponibles
 * /quit               : quitter GrinChat
 */
public class ClientConsole {

    /**
     * Point d'entrée du programme.
     *
     * Les paramètres attendus sont :
     * 1. Adresse IP du serveur RMI.
     * 2. Pseudo de l'utilisateur.
     * 3. Adresse IP du client.
     * 4. Port TCP du client.
     * 5. Nom du groupe.
     *
     * Exemple :
     * localhost Mariam 127.0.0.1 5001 L3-GL
     */
    public static void main(String[] args) {

        // Vérification du nombre de paramètres fournis.
        if (args.length != 5) {
            afficherUtilisation();
            return;
        }

        // Récupération des paramètres de connexion.
        String hoteRmi = args[0];
        String pseudo = args[1];
        String ipClient = args[2];
        String groupe = args[4];

        // Conversion du port TCP en entier.
        int portTcp;

        try {
            portTcp = Integer.parseInt(args[3]);
        } catch (NumberFormatException e) {
            System.err.println("Le port TCP doit être un nombre.");
            return;
        }

        // Vérification de la validité du port.
        if (portTcp < 1 || portTcp > 65535) {
            System.err.println(
                    "Le port TCP doit être compris entre 1 et 65535."
            );
            return;
        }

        try {
            // Connexion au registre RMI du serveur d'annuaire.
            Registry registre = LocateRegistry.getRegistry(hoteRmi, 1099);

            // Récupération de l'objet distant Annuaire.
            Annuaire annuaire = (Annuaire) registre.lookup("Annuaire");

            System.out.println("Connexion à l'annuaire RMI réussie.");

            // Création du transport TCP de cet utilisateur.
            try (TransportTcp transport = new TransportTcp(
                    pseudo,
                    ipClient,
                    portTcp,
                    groupe,
                    annuaire
            )) {

                // Enregistrement du traitement des messages reçus.
                transport.surReception(message -> {
                    System.out.println();
                    System.out.println("========== NOUVEAU MESSAGE ==========");
                    System.out.println(
                            message.getEmetteur() + " : "
                                    + message.getTexte()
                    );
                    System.out.println("=====================================");
                    System.out.print("> ");
                });

                // Démarrage du serveur TCP et inscription dans l'annuaire.
                transport.demarrer();

                // Lancement de l'interface console.
                lancerConsole(transport, annuaire, pseudo, groupe);
            }

        } catch (Exception e) {
            System.err.println(
                    "Erreur de connexion : " + e.getMessage()
            );
            e.printStackTrace();
        }
    }

    /**
     * Affiche les informations nécessaires au démarrage du client.
     */
    private static void afficherUtilisation() {

        System.out.println("======================================");
        System.out.println("       CLIENT CONSOLE GRINCHAT");
        System.out.println("======================================");
        System.out.println("Utilisation :");
        System.out.println(
                "ClientConsole <hoteRmi> <pseudo> <ipClient> <portTcp> <groupe>"
        );
        System.out.println();
        System.out.println("Exemple :");
        System.out.println(
                "ClientConsole localhost Mariam 127.0.0.1 5001 L3-GL"
        );
    }

    /**
     * Gère les commandes saisies par l'utilisateur.
     *
     * @param transport transport TCP utilisé pour communiquer
     * @param annuaire annuaire RMI permettant de consulter les membres
     * @param pseudo pseudo de l'utilisateur connecté
     * @param groupe groupe de l'utilisateur
     */
    private static void lancerConsole(
            TransportTcp transport,
            Annuaire annuaire,
            String pseudo,
            String groupe
    ) {

        // Scanner permettant de lire les commandes au clavier.
        Scanner scanner = new Scanner(System.in);

        // Affichage des commandes disponibles.
        afficherCommandes();

        // Lecture des commandes tant que l'utilisateur ne quitte pas.
        while (true) {

            System.out.print("> ");

            // Vérification que le terminal fournit encore des données.
            if (!scanner.hasNextLine()) {
                System.out.println("Fin de la saisie. Déconnexion...");
                break;
            }

            String commande = scanner.nextLine().trim();

            // Vérification d'une commande vide.
            if (commande.isEmpty()) {
                continue;
            }

            // Commande pour quitter l'application.
            if (commande.equalsIgnoreCase("/quit")) {
                System.out.println("Déconnexion de GrinChat...");
                break;
            }

            // Commande pour afficher l'aide.
            if (commande.equalsIgnoreCase("/aide")) {
                afficherCommandes();
                continue;
            }

            // Commande pour afficher les membres du groupe.
            if (commande.equalsIgnoreCase("/membres")) {
                afficherMembres(annuaire, groupe);
                continue;
            }

            // Commande pour envoyer un message à un membre.
            if (commande.startsWith("/msg ")) {
                envoyerMessagePrive(
                        transport,
                        pseudo,
                        groupe,
                        commande
                );
                continue;
            }

            // Commande pour envoyer un message à tout le groupe.
            if (commande.startsWith("/all ")) {
                diffuserMessage(
                        transport,
                        pseudo,
                        groupe,
                        commande
                );
                continue;
            }

            // Toute autre commande est considérée comme inconnue.
            System.out.println("Commande inconnue. Tapez /aide.");
        }
    }

    /**
     * Affiche les différentes commandes disponibles.
     */
    private static void afficherCommandes() {

        System.out.println();
        System.out.println("========== COMMANDES GRINCHAT ==========");
        System.out.println("/msg pseudo message : message privé");
        System.out.println("/all message        : message au groupe");
        System.out.println("/membres            : afficher les membres");
        System.out.println("/aide               : afficher les commandes");
        System.out.println("/quit               : quitter l'application");
        System.out.println("========================================");
    }

    /**
     * Recherche et affiche les membres d'un groupe.
     *
     * @param annuaire annuaire RMI
     * @param groupe groupe à consulter
     */
    private static void afficherMembres(
            Annuaire annuaire,
            String groupe
    ) {

        try {
            // Demande à l'annuaire la liste des membres du groupe.
            var membres = annuaire.membres(groupe);

            System.out.println();
            System.out.println("Membres du groupe " + groupe + " :");

            // Affichage de chaque membre.
            if (membres.isEmpty()) {
                System.out.println("Aucun membre connecté.");
            } else {
                membres.forEach(
                        membre -> System.out.println("- " + membre)
                );
            }

        } catch (Exception e) {
            System.err.println(
                    "Impossible de récupérer les membres : "
                            + e.getMessage()
            );
        }
    }

    /**
     * Envoie un message privé à un utilisateur.
     *
     * Format attendu :
     * /msg pseudo texte du message
     *
     * @param transport transport TCP
     * @param pseudo expéditeur
     * @param groupe groupe concerné
     * @param commande commande saisie
     */
    private static void envoyerMessagePrive(
            TransportTcp transport,
            String pseudo,
            String groupe,
            String commande
    ) {

        // Séparation de la commande, du destinataire et du message.
        String[] parties = commande.split("\\s+", 3);

        // Vérification des informations fournies.
        if (parties.length < 3 || parties[2].isBlank()) {
            System.out.println("Utilisation : /msg pseudo message");
            return;
        }

        String destinataire = parties[1];
        String texte = parties[2];

        // Création de l'objet Message.
        Message message = creerMessage(pseudo, groupe, texte);

        try {
            // Envoi du message au destinataire.
            transport.envoyer(destinataire, message);

            System.out.println(
                    "Message envoyé à " + destinataire + "."
            );

        } catch (Exception e) {
            System.err.println("Erreur d'envoi : " + e.getMessage());
        }
    }

    /**
     * Diffuse un message à tous les membres du groupe.
     *
     * Format attendu :
     * /all texte du message
     *
     * @param transport transport TCP
     * @param pseudo expéditeur
     * @param groupe groupe concerné
     * @param commande commande saisie
     */
    private static void diffuserMessage(
            TransportTcp transport,
            String pseudo,
            String groupe,
            String commande
    ) {

        // Récupération du texte après la commande /all.
        String texte = commande.substring(5).trim();

        // Vérification du contenu du message.
        if (texte.isEmpty()) {
            System.out.println("Le message ne peut pas être vide.");
            return;
        }

        // Création de l'objet Message.
        Message message = creerMessage(pseudo, groupe, texte);

        try {
            // Diffusion du message à tous les membres du groupe.
            transport.diffuser(groupe, message);

            System.out.println(
                    "Message diffusé au groupe " + groupe + "."
            );

        } catch (Exception e) {
            System.err.println(
                    "Erreur de diffusion : " + e.getMessage()
            );
        }
    }

    /**
     * Crée un nouveau message de type CHAT.
     *
     * Un identifiant unique est généré pour chaque message.
     *
     * @param pseudo expéditeur du message
     * @param groupe groupe concerné
     * @param texte contenu du message
     * @return message prêt à être envoyé
     */
    private static Message creerMessage(
            String pseudo,
            String groupe,
            String texte
    ) {

        return new Message(
                UUID.randomUUID().toString(),
                TypeMessage.CHAT,
                pseudo,
                groupe,
                texte
        );
    }
}