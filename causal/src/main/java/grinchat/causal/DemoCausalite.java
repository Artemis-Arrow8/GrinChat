package grinchat.causal;

// Classes partagées du module commun
import grinchat.commun.CausalTransparent;
import grinchat.commun.CoucheCausale;
import grinchat.commun.GenerateurMessages;
import grinchat.commun.Message;

import java.util.List;

// Démonstration de l'impact de la livraison causale sur l'affichage d'un message en retard
public class DemoCausalite {

    public static void main(String[] args) {
        System.out.println("Écran de Cheick SANS délivrance causale :");
        jouer(new CausalTransparent("cheick", "grin"));

        System.out.println("Écran de Cheick AVEC délivrance causale :");
        jouer(new DelivranceCausale("cheick", "grin"));
    }

    // Simule l'arrivée désordonnée : la réponse de Bako arrive avant la question d'Awa
    private static void jouer(CoucheCausale couche) {
        List<Message> messages = GenerateurMessages.scenarioAwaBako();
        Message question = messages.get(0);
        Message reponse = messages.get(1);

        // Affiche chaque message au moment où la couche causale le délivre
        couche.surDelivrance(m -> System.out.println("  " + m.getEmetteur() + " : " + m.getTexte()));
        couche.recevoir(reponse); // Mise en attente avec DelivranceCausale, affichage immédiat sinon
        couche.recevoir(question); // Débloque ensuite la réponse avec DelivranceCausale
        System.out.println();
    }
}