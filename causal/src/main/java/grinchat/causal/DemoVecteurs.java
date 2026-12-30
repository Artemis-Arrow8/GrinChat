package grinchat.causal;

// Classes partagées du module commun
import grinchat.commun.Message;
import grinchat.commun.ReseauLocal;
import grinchat.commun.TransportLocal;

import java.util.List;

// Démonstration : détecte les messages concurrents avec les horloges vectorielles
public class DemoVecteurs {

    public static void main(String[] args) {
        // Faux réseau FIFO sans doublon pour isoler la logique causale
        ReseauLocal reseau = new ReseauLocal(false, 0);
        List<String> membres = List.of("awa", "bako", "cheick");

        // Création des trois participants du groupe "grin"
        Participant awa = new Participant("awa", "grin", membres, new TransportLocal("awa", "grin", reseau));
        Participant bako = new Participant("bako", "grin", membres, new TransportLocal("bako", "grin", reseau));
        Participant cheick = new Participant("cheick", "grin", membres, new TransportLocal("cheick", "grin", reseau));

        // Awa lance la discussion et tous les membres reçoivent m1
        Message m1 = awa.envoyer("Rendez-vous à 18 h", null);
        reseau.livrerTout();

        // Réponses simultanées : Bako et Cheick réagissent à m1 sans s'être encore lus
        Message m2 = bako.envoyer("OK", m1.getId());
        Message m3 = cheick.envoyer("Je serai en retard", m1.getId());
        reseau.livrerTout();

        // Affiche l'écran d'Awa (avec marquage des messages concurrents)
        awa.afficher();
        System.out.println();

        // Compare les paires de messages pour vérifier concurrence vs lien causal
        comparer(m1, m2);
        comparer(m1, m3);
        comparer(m2, m3);
    }

    // Affiche si deux messages sont concurrents ou liés causalement, avec leurs vecteurs
    private static void comparer(Message a, Message b) {
        String resultat;
        if (HorlogeVectorielle.concurrents(a, b)) {
            resultat = "concurrents";
        } else {
            resultat = "liés causalement";
        }
        System.out.println(a.getId() + " " + a.getVecteur() + " et "
                + b.getId() + " " + b.getVecteur() + " : " + resultat);
    }
}