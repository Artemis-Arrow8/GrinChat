package grinchat.commun;

import java.util.ArrayList;
import java.util.List;

// Cette classe fabrique des jeux de messages prêts pour les tests
public class GenerateurMessages {

    // Scénario type : Awa pose une question, Bako y répond (Cheick recevra les deux)
    public static List<Message> scenarioAwaBako() {
        Message question = new Message("awa-1", TypeMessage.CHAT, "awa", "grin", "Rendez-vous à 18 h");
        question.setLamport(1);                              // Horloge de Lamport initiale
        question.getVecteur().put("awa", 1);                  // Vecteur : Awa a envoyé 1 message

        Message reponse = new Message("bako-1", TypeMessage.CHAT, "bako", "grin", "OK");
        reponse.setReponseA("awa-1");                         // Lien vers le message d'Awa
        reponse.setLamport(3);                                // Horloge de Lamport après réception/réponse
        reponse.getVecteur().put("awa", 1);                   // Vecteur : connaît 1 message d'Awa
        reponse.getVecteur().put("bako", 1);                  // Vecteur : Bako a envoyé 1 message

        List<Message> liste = new ArrayList<>();
        liste.add(question);
        liste.add(reponse);
        return liste;
    }

    // Génère une suite de N messages simples d'un même émetteur
    public static List<Message> generer(String emetteur, String groupe, int nombre) {
        List<Message> liste = new ArrayList<>();
        for (int i = 1; i <= nombre; i++) {
            Message m = new Message(emetteur + "-" + i, TypeMessage.CHAT, emetteur, groupe, "message " + i);
            m.setLamport(i);
            m.getVecteur().put(emetteur, i);
            liste.add(m);
        }
        return liste;
    }
}