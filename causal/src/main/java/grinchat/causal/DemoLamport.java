package grinchat.causal;

import java.util.ArrayList;
// Pour trier les événements selon leurs estampilles
import java.util.Comparator;
import java.util.List;

// Démonstration de l'ordre total de Lamport et de ses limites face à la causalité
public class DemoLamport {

    // Représente un événement horodaté sur un site donné
    private record Evenement(long h, String site, String texte) {
    }

    public static void main(String[] args) {
        HorlogeLamport awa = new HorlogeLamport();
        HorlogeLamport bako = new HorlogeLamport();
        HorlogeLamport cheick = new HorlogeLamport();
        List<Evenement> liste = new ArrayList<>();

        // Cheick exécute deux actions locales isolées (aucun message échangé)
        liste.add(new Evenement(cheick.avancer(), "cheick", "événement local"));
        liste.add(new Evenement(cheick.avancer(), "cheick", "événement local"));

        // Scénario causal : Awa envoie une question, Bako la reçoit puis répond
        long envoi = awa.avancer();
        liste.add(new Evenement(envoi, "awa", "envoie « Rendez-vous à 18 h »"));
        liste.add(new Evenement(bako.recevoir(envoi), "bako", "reçoit la question"));
        liste.add(new Evenement(bako.avancer(), "bako", "envoie « OK »"));

        // Ordre total (H, site) : trie d'abord par horloge H, puis départage par le nom du site
        liste.sort(Comparator.comparing(Evenement::h).thenComparing(Evenement::site));

        System.out.println("Ordre total (H, i) :");
        for (Evenement e : liste) {
            System.out.println("  (" + e.h() + ", " + e.site() + ") " + e.texte());
        }

        System.out.println();
        System.out.println("a = envoi d'Awa (H=1), b = deuxième événement de Cheick (H=2)");
        System.out.println("H(a) < H(b), pourtant Cheick n'a rien reçu d'Awa : a n'est pas la cause de b.");
    }
}