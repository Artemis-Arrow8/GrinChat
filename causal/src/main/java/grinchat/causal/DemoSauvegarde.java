package grinchat.causal;

// Classes partagées du module commun
import grinchat.commun.ReseauLocal;
import grinchat.commun.TransportLocal;

import java.util.List;

// Démonstration : compare une sauvegarde Chandy-Lamport (cohérente) et une sauvegarde par horloge physique
public class DemoSauvegarde {

    private static final List<String> MEMBRES = List.of("awa", "bako", "cheick"); // Membres du groupe "grin"

    public static void main(String[] args) {
        sauvegardeChandyLamport();
        coupureHorlogePhysique();
    }

    // Fabrique un participant relié au faux réseau local
    private static Participant creer(String pseudo, ReseauLocal reseau) {
        return new Participant(pseudo, "grin", MEMBRES, new TransportLocal(pseudo, "grin", reseau));
    }

    // Scénario 1 : cliché global avec marqueurs (FIFO obligatoire), puis restauration
    private static void sauvegardeChandyLamport() {
        // false : respecte l'ordre FIFO entre deux membres, requis par Chandy-Lamport
        ReseauLocal reseau = new ReseauLocal(false, 0);
        Participant awa = creer("awa", reseau);
        Participant bako = creer("bako", reseau);
        Participant cheick = creer("cheick", reseau);

        // Messages en transit au moment où Awa déclenche la sauvegarde
        awa.envoyer("Rendez-vous à 18 h", null);
        bako.envoyer("Qui apporte le thé ?", null);
        awa.demarrerSauvegarde();
        cheick.envoyer("Bonsoir à tous", null);
        reseau.livrerTout();

        System.out.println("1) Sauvegarde Chandy-Lamport");
        EtatLocal etatAwa = awa.getSauvegarde().getEtat();
        EtatLocal etatBako = bako.getSauvegarde().getEtat();
        EtatLocal etatCheick = cheick.getSauvegarde().getEtat();
        new Coupure(List.of(etatAwa, etatBako, etatCheick)).afficher();

        // Poursuite de la conversation après le cliché, puis retour à l'état sauvegardé
        awa.envoyer("Message écrit après la sauvegarde", null);
        reseau.livrerTout();
        System.out.println();
        System.out.println("Avant la restauration :");
        awa.afficher();

        reseau.vider(); // Purge les messages encore en transit avant reprise
        awa.restaurer(etatAwa);
        bako.restaurer(etatBako);
        cheick.restaurer(etatCheick);
        System.out.println("Après la restauration :");
        awa.afficher();
        bako.afficher();
        cheick.afficher();
    }

    // Scénario 2 : chaque membre fait une photo à « 18 h 00 » locales, mais l'horloge de Bako dérive
    private static void coupureHorlogePhysique() {
        ReseauLocal reseau = new ReseauLocal(false, 0);
        Participant awa = creer("awa", reseau);
        Participant bako = creer("bako", reseau);
        Participant cheick = creer("cheick", reseau);

        EtatLocal etatAwa = awa.photo();         // 18 h 00 chez Awa (avant l'envoi)
        EtatLocal etatCheick = cheick.photo();   // 18 h 00 chez Cheick (avant l'envoi)
        awa.envoyer("Rendez-vous à 18 h", null);
        reseau.livrerTout();
        EtatLocal etatBako = bako.photo();       // 18 h 00 chez Bako (en retard : a déjà reçu le message)

        System.out.println();
        System.out.println("2) Sauvegarde « à la même heure » sur chaque téléphone");
        new Coupure(List.of(etatAwa, etatBako, etatCheick)).afficher();
        System.out.println("  Bako a reçu un message qu'Awa n'a pas encore envoyé dans sa sauvegarde.");
    }
}