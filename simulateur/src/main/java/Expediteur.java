
import java.io.*;
import java.net.*;

public class Expediteur {

    public static void main(String[] args) {

        // Envoyer 100 messages
        for (int i = 1; i <= 100; i++) {

            try (Socket socket = new Socket("localhost", 5000);
                 PrintWriter redacteur = new PrintWriter(
                         socket.getOutputStream(), true)) {

                // Préparer un message simple
                String message = "Message numéro " + i;

                // Envoyer le message au simulateur
                redacteur.println(message);

                System.out.println("Envoyé : " + message);

            } catch (IOException e) {
                System.out.println("Erreur : " + e.getMessage());
            }
        }
    }
}
