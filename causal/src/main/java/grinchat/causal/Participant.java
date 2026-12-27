package grinchat.causal;

// Classes partagées du module commun
import grinchat.commun.Message;
import grinchat.commun.Transport;
import grinchat.commun.TypeMessage;

import java.util.ArrayList;
import java.util.List;

// Un membre du groupe : assemble le transport, la délivrance causale et la sauvegarde Chandy-Lamport
public class Participant {

    private String pseudo;                            // Pseudo de ce membre
    private String groupe;                            // Groupe de discussion actif
    private Transport transport;                      // Couche d'envoi et de réception réseau
    private DelivranceCausale causal;                 // Gestion de l'ordre causal et des horloges
    private ChandyLamport sauvegarde;                 // Gestion des clichés globaux (marqueurs & transit)
    private List<Message> historique = new ArrayList<>(); // Messages déjà délivrés ou envoyés localement

    // Initialise le membre et branche les callbacks de délivrance causale et de réception réseau
    public Participant(String pseudo, String groupe, List<String> membres, Transport transport) {
        this.pseudo = pseudo;
        this.groupe = groupe;
        this.transport = transport;
        this.causal = new DelivranceCausale(pseudo, groupe);
        this.causal.surDelivrance(m -> historique.add(m));
        this.sauvegarde = new ChandyLamport(pseudo, groupe, membres, transport, () -> photo());
        transport.surReception(m -> recevoir(m));
    }

    // Prépare un message causalement horodaté, l'ajoute à l'historique puis le diffuse au groupe
    public synchronized Message envoyer(String texte, String reponseA) {
        Message m = causal.preparer(texte, reponseA);
        historique.add(m);
        transport.diffuser(groupe, m);
        return m;
    }

    // Route les messages entrants : marqueurs vers la sauvegarde, messages normaux vers transit + causalité
    private synchronized void recevoir(Message m) {
        if (m.getType() == TypeMessage.MARQUEUR) {
            sauvegarde.recevoirMarqueur(m);
        } else {
            sauvegarde.noterMessage(m);
            causal.recevoir(m);
        }
    }

    // Capture l'état local courant (historique, tampon d'attente, horloge vectorielle et Lamport)
    public synchronized EtatLocal photo() {
        return new EtatLocal(pseudo, historique, causal.getAttente(),
                causal.getVecteur(), causal.getLamport());
    }

    // Déclenche manuellement une sauvegarde Chandy-Lamport depuis ce membre
    public synchronized void demarrerSauvegarde() {
        sauvegarde.demarrer();
    }

    // Restaure l'historique et l'état causal, puis rejoue les messages qui étaient en transit
    public synchronized void restaurer(EtatLocal etat) {
        historique.clear();
        historique.addAll(etat.getHistorique());
        causal.restaurer(etat);
        for (Message m : etat.getEnTransit()) {
            causal.recevoir(m);
        }
    }

    // Donne accès au module de sauvegarde de ce membre
    public ChandyLamport getSauvegarde() { return sauvegarde; }

    // Retourne une copie défensive de l'historique local
    public synchronized List<Message> getHistorique() { return new ArrayList<>(historique); }

    // Affiche l'écran du membre et annote les messages concurrents selon l'horloge vectorielle
    public synchronized void afficher() {
        System.out.println("Écran de " + pseudo + " :");
        for (Message m : historique) {
            String ligne = "  " + m;
            for (Message autre : historique) {
                if (HorlogeVectorielle.concurrents(m, autre)) {
                    ligne += " [concurrent avec " + autre.getId() + "]";
                }
            }
            System.out.println(ligne);
        }
    }
}