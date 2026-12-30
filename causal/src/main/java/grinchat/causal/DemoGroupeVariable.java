package grinchat.causal;

// Classes partagées du module commun
import grinchat.commun.Message;

// Démonstration : gestion d'un groupe de taille variable (arrivée et départ d'un membre)
public class DemoGroupeVariable {

    public static void main(String[] args) {
        // Groupe initial composé d'Awa et Bako
        DelivranceCausale awa = creer("awa");
        DelivranceCausale bako = creer("bako");

        bako.recevoir(awa.preparer("Bonjour", null));
        System.out.println("Au départ, vecteur d'Awa : " + awa.getVecteur());

        // Arrivée de Dado : il initialise son vecteur à partir d'un membre déjà présent
        DelivranceCausale dado = creer("dado");
        dado.rejoindre(awa.getVecteur());
        Message m = dado.preparer("Je viens d'arriver", null);
        awa.recevoir(m.copie());                              // Copies séparées pour éviter le partage d'état
        bako.recevoir(m.copie());
        System.out.println("Dado est arrivé, vecteur d'Awa : " + awa.getVecteur());

        // Départ de Dado : retrait de son entrée dans les horloges vectorielles
        awa.retirerMembre("dado");
        bako.retirerMembre("dado");
        System.out.println("Dado est parti, vecteur d'Awa : " + awa.getVecteur());

        // La conversation se poursuit entre Awa et Bako
        bako.recevoir(awa.preparer("On continue à deux", null));
    }

    // Instancie une couche causale pour le groupe "grin" avec affichage à la délivrance
    private static DelivranceCausale creer(String pseudo) {
        DelivranceCausale couche = new DelivranceCausale(pseudo, "grin");
        couche.surDelivrance(m -> System.out.println("  [" + pseudo + "] " + m.getEmetteur() + " : " + m.getTexte()));
        return couche;
    }
}