package grinchat.reseau;

import grinchat.commun.Adresse;
import grinchat.commun.Annuaire;
import grinchat.commun.Message;
import grinchat.commun.Transport;

import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.function.Consumer;

/**
 * Cette classe implémente l'interface Transport.
 *
 * Elle assure la communication entre les clients GrinChat
 * en utilisant TCP pour les échanges de messages et RMI
 * pour retrouver les adresses des autres utilisateurs.
 */
public class TransportTcp implements Transport, AutoCloseable {

    /**
     * Pseudo de l'utilisateur connecté.
     */
    private final String pseudo;

    /**
     * Adresse IP ou nom réseau de l'utilisateur.
     */
    private final String ip;

    /**
     * Port TCP sur lequel le client reçoit les messages.
     */
    private final int port;

    /**
     * Groupe auquel appartient l'utilisateur.
     */
    private final String groupe;

    /**
     * Référence vers l'annuaire RMI.
     * L'annuaire permet de retrouver les adresses des utilisateurs.
     */
    private final Annuaire annuaire;

    /**
     * Serveur TCP personnel de l'utilisateur.
     */
    private ServeurTcp serveur;

    /**
     * Fonction chargée de traiter les messages reçus.
     */
    private Consumer<Message> traitant;

    /**
     * Constructeur du transport TCP.
     *
     * @param pseudo pseudo de l'utilisateur
     * @param ip adresse réseau de l'utilisateur
     * @param port port TCP utilisé par l'utilisateur
     * @param groupe groupe auquel appartient l'utilisateur
     * @param annuaire référence vers l'annuaire RMI
     */
    public TransportTcp(
            String pseudo,
            String ip,
            int port,
            String groupe,
            Annuaire annuaire
    ) {

        this.pseudo = pseudo;
        this.ip = ip;
        this.port = port;
        this.groupe = groupe;
        this.annuaire = annuaire;
    }

    /**
     * Démarre le transport TCP de l'utilisateur.
     *
     * Cette méthode :
     * 1. Crée le serveur TCP personnel.
     * 2. Démarre l'écoute des connexions.
     * 3. Inscrit l'utilisateur dans l'annuaire RMI.
     */
    public void demarrer() throws Exception {

        // Création du serveur TCP associé à cet utilisateur.
        serveur = new ServeurTcp(port, message -> {

            // Transmet le message reçu au traitement enregistré.
            if (traitant != null) {

                traitant.accept(message);
            }
        });

        // Démarrage du serveur TCP.
        serveur.demarrer();

        // Inscription du client dans l'annuaire RMI.
        // L'annuaire enregistre son pseudo, son adresse, son port et son groupe.
        annuaire.inscrire(pseudo, ip, port, groupe);

        System.out.println(
                pseudo + " est connecté au groupe " + groupe
        );
    }

    /**
     * Envoie un message à un utilisateur précis.
     *
     * L'annuaire est interrogé pour retrouver l'adresse du destinataire.
     * Ensuite, le message est transmis par une connexion TCP.
     *
     * @param pseudoDest pseudo de l'utilisateur destinataire
     * @param message message à envoyer
     */
    @Override
    public void envoyer(String pseudoDest, Message message) {

        // Vérification du pseudo du destinataire.
        if (pseudoDest == null || pseudoDest.isBlank()) {

            throw new IllegalArgumentException(
                    "Destinataire invalide."
            );
        }

        // Vérification de l'existence du message.
        if (message == null) {

            throw new IllegalArgumentException(
                    "Message vide."
            );
        }

        try {

            // Recherche de l'adresse du destinataire dans l'annuaire.
            Adresse adresse = annuaire.rechercher(pseudoDest);

            // Si aucune adresse n'est trouvée, le destinataire
            // n'est pas enregistré dans l'annuaire.
            if (adresse == null) {

                throw new IllegalStateException(
                        "Utilisateur introuvable : " + pseudoDest
                );
            }

            // Envoi du message avec plusieurs tentatives possibles.
            envoyerAvecTentatives(adresse, message);

        } catch (Exception e) {

            // Transformation de l'erreur en exception explicite.
            throw new IllegalStateException(
                    "Impossible d'envoyer le message à " + pseudoDest,
                    e
            );
        }
    }

    /**
     * Effectue l'envoi TCP d'un message avec trois tentatives maximum.
     *
     * Si une connexion échoue temporairement, le programme attend
     * un court instant avant de réessayer.
     *
     * @param adresse adresse réseau du destinataire
     * @param message message à transmettre
     * @throws Exception si les trois tentatives échouent
     */
    private void envoyerAvecTentatives(
            Adresse adresse,
            Message message
    ) throws Exception {

        // Mémorise la dernière erreur rencontrée.
        Exception derniereErreur = null;

        // Effectue au maximum trois tentatives d'envoi.
        for (int tentative = 1; tentative <= 3; tentative++) {

            try (Socket socket = new Socket(
                    adresse.ip(),
                    adresse.port()
            );
                 PrintWriter sortie = new PrintWriter(
                         socket.getOutputStream(),
                         true,
                         StandardCharsets.UTF_8
                 )) {

                // Conversion du message en JSON puis envoi sur TCP.
                // println ajoute un retour à la ligne pour délimiter le message.
                sortie.println(JsonMessageCodec.encoder(message));

                // L'envoi a réussi : on quitte la méthode.
                return;

            } catch (Exception e) {

                // Enregistre l'erreur pour pouvoir l'afficher si nécessaire.
                derniereErreur = e;

                System.err.println(
                        "Tentative " + tentative + "/3 échouée."
                );

                // Attend 500 millisecondes avant la prochaine tentative.
                Thread.sleep(500);
            }
        }

        // Si les trois tentatives ont échoué, on signale l'échec.
        throw new Exception(
                "Échec après trois tentatives.",
                derniereErreur
        );
    }

    /**
     * Diffuse un message à tous les membres d'un groupe.
     *
     * L'annuaire fournit la liste des membres.
     * Le message est envoyé individuellement à chaque membre,
     * sauf à l'expéditeur lui-même.
     *
     * @param groupe groupe destinataire
     * @param message message à diffuser
     */
    @Override
    public void diffuser(String groupe, Message message) {

        try {

            // Récupération de la liste des membres du groupe.
            List<String> membres = annuaire.membres(groupe);

            // Parcours de tous les membres du groupe.
            for (String membre : membres) {

                // On évite d'envoyer le message à son propre expéditeur.
                if (!membre.equals(pseudo)) {

                    // Chaque destinataire reçoit une copie du message.
                    envoyer(membre, message.copie());
                }
            }

        } catch (Exception e) {

            // Signale une erreur survenue pendant la diffusion.
            throw new IllegalStateException(
                    "Erreur lors de la diffusion au groupe " + groupe,
                    e
            );
        }
    }

    /**
     * Enregistre la fonction qui sera appelée lorsqu'un message
     * sera reçu par le serveur TCP.
     *
     * @param traitant fonction chargée de traiter les messages reçus
     */
    @Override
    public void surReception(Consumer<Message> traitant) {

        this.traitant = traitant;
    }

    /**
     * Ferme le serveur TCP et retire l'utilisateur de l'annuaire.
     *
     * Cette méthode permet de quitter proprement le groupe.
     */
    @Override
    public void close() throws Exception {

        // Fermeture du serveur TCP personnel.
        if (serveur != null) {

            serveur.close();
        }

        try {

            // Suppression de l'utilisateur dans l'annuaire RMI.
            annuaire.quitter(pseudo, groupe);

        } catch (Exception e) {

            // Affiche une erreur si la déconnexion de l'annuaire échoue.
            System.err.println(
                    "Impossible de quitter l'annuaire : " + e.getMessage()
            );
        }
    }
}