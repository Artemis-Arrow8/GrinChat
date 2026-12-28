import java.io.*;
import java.net.*;

public class Expediteur {

    public static void main(String[] args) {

        for (int i = 1; i <= 10; i++) {

            try (Socket socket = new Socket("localhost", 5000);
                 PrintWriter redacteur = new PrintWriter(
                         socket.getOutputStream(), true)) {

                redacteur.println("Message numéro " + i);

                System.out.println("Envoyé : Message numéro " + i);

            } catch (IOException e) {
                System.out.println("Erreur : " + e.getMessage());
            }
        }
    }
}