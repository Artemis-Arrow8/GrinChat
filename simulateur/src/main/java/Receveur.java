import java.io.*;
import java.net.*;

public class Receveur {

    public static void main(String[] args) {

        try (ServerSocket serveur = new ServerSocket(6000)) {

            System.out.println("Receveur en attente sur le port 6000...");

            while (true) {
                Socket client = serveur.accept();

                BufferedReader lecteur = new BufferedReader(
                        new InputStreamReader(client.getInputStream())
                );

                String message = lecteur.readLine();

                System.out.println("Message reçu : " + message);

                client.close();
            }

        } catch (IOException e) {
            System.out.println("Erreur : " + e.getMessage());
        }
    }
}