package grinchat.reseau;
import grinchat.commun.Message;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.function.Consumer;

/**
 * Cette classe représente le serveur TCP d'un client GrinChat.
 *
 * Chaque client possède son propre serveur TCP afin de recevoir
 * les messages envoyés par les autres membres du groupe.
 *
 * Les messages sont reçus sous forme de lignes JSON.
 */
public class ServeurTcp implements AutoCloseable {

    /**
     * Port TCP sur lequel le serveur écoute les connexions.
     */
    private final int port;

    /**
     * Fonction appelée lorsqu'un message est reçu.
     * Elle permet de transmettre le message au reste de l'application.
     */
    private final Consumer<Message> traitant;

    /**
     * Socket serveur qui attend les connexions des autres clients.
     */
    private ServerSocket serveur;

    /**
     * Indique si le serveur est actif.
     *
     * volatile permet aux différents threads de voir les changements
     * de cette variable.
     */
    private volatile boolean actif;

    /**
     * Constructeur du serveur TCP.
     *
     * @param port port utilisé pour recevoir les connexions
     * @param traitant traitement à effectuer à la réception d'un message
     */
    public ServeurTcp(int port, Consumer<Message> traitant) {

        this.port = port;
        this.traitant = traitant;
    }

    /**
     * Démarre le serveur TCP.
     *
     * Un premier thread attend les connexions entrantes.
     * Lorsqu'un client se connecte, un autre thread est créé
     * pour traiter sa communication.
     *
     * @throws Exception si le serveur ne peut pas démarrer
     */
    public void demarrer() throws Exception {

        // Création du serveur TCP sur le port choisi.
        serveur = new ServerSocket(port);

        // Le serveur est maintenant actif.
        actif = true;

        // Création du thread chargé d'attendre les connexions.
        Thread thread = new Thread(() -> {

            System.out.println(
                    "Serveur TCP en écoute sur le port " + port
            );

            // Le serveur continue d'attendre tant qu'il est actif.
            while (actif) {

                try {

                    // Attend la connexion d'un autre client.
                    Socket socket = serveur.accept();

                    // Création d'un thread pour traiter cette connexion.
                    Thread traitement = new Thread(
                            () -> recevoir(socket)
                    );

                    // Le thread s'arrêtera automatiquement
                    // lorsque l'application principale se terminera.
                    traitement.setDaemon(true);

                    // Démarrage du traitement de la connexion.
                    traitement.start();

                } catch (Exception e) {

                    // On affiche l'erreur uniquement si le serveur
                    // est toujours censé fonctionner.
                    if (actif) {

                        System.err.println(
                                "Erreur serveur TCP : " + e.getMessage()
                        );
                    }
                }
            }
        });

        // Attribution d'un nom au thread principal du serveur.
        thread.setName("Serveur-TCP-" + port);

        // Le thread est un thread secondaire de l'application.
        thread.setDaemon(true);

        // Démarrage de l'écoute des connexions.
        thread.start();
    }

    /**
     * Reçoit et traite les messages envoyés par un client distant.
     *
     * Chaque ligne reçue correspond à un message JSON.
     *
     * @param socket connexion TCP établie avec le client distant
     */
    private void recevoir(Socket socket) {

        // try-with-resources ferme automatiquement
        // la socket et le lecteur à la fin du traitement.
        try (socket;
             BufferedReader lecteur = new BufferedReader(
                     new InputStreamReader(
                             socket.getInputStream(),
                             StandardCharsets.UTF_8
                     ))) {

            String ligne;

            // Lecture des lignes envoyées par le client.
            while ((ligne = lecteur.readLine()) != null) {

                // Conversion du JSON reçu en objet Message.
                Message message = JsonMessageCodec.decoder(ligne);

                System.out.println("Message reçu : " + message);

                // Transmission du message au traitement de l'application.
                if (traitant != null) {

                    traitant.accept(message);
                }
            }

        } catch (Exception e) {

            // Affichage d'une erreur si la réception échoue.
            System.err.println(
                    "Erreur de réception : " + e.getMessage()
            );
        }
    }

    /**
     * Arrête proprement le serveur TCP.
     *
     * La fermeture de la socket permet également de débloquer
     * le thread qui attendait une nouvelle connexion.
     *
     * @throws Exception si la fermeture échoue
     */
    @Override
    public void close() throws Exception {

        // Indique que le serveur doit s'arrêter.
        actif = false;

        // Ferme la socket si elle existe et qu'elle est encore ouverte.
        if (serveur != null && !serveur.isClosed()) {

            serveur.close();
        }
    }
}