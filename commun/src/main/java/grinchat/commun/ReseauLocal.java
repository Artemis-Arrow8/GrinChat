package grinchat.commun;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
// Pour tirer au sort l'ordre ou la duplication des messages
import java.util.Random;

// Faux réseau : stocke les messages en transit et les livre à la demande (pour les tests)
public class ReseauLocal {

    // Représente un message en cours de transport d'un client à un autre
    private record Envoi(String de, String vers, Message message) {
    }

    private Map<String, TransportLocal> clients = new HashMap<>();   // Clients connectés (pseudo -> transport)
    private List<Envoi> enCours = new ArrayList<>();                 // Messages pas encore livrés
    private boolean melange;                                         // true : ordre aléatoire ; false : FIFO par paire (TCP)
    private double tauxDoublon;                                      // Probabilité de dupliquer un message (0.0 à 1.0)
    private Random hasard = new Random();

    // Configure le faux réseau (ordre des messages et duplication)
    public ReseauLocal(boolean melange, double tauxDoublon) {
        this.melange = melange;
        this.tauxDoublon = tauxDoublon;
    }

    // Enregistre un client sur le réseau local
    synchronized void connecter(TransportLocal client) {
        clients.put(client.getPseudo(), client);
    }

    // Place une copie du message en transit (et parfois un doublon)
    synchronized void ajouter(String de, String vers, Message m) {
        enCours.add(new Envoi(de, vers, m.copie()));
        if (hasard.nextDouble() < tauxDoublon) {
            enCours.add(new Envoi(de, vers, m.copie()));
        }
    }

    // Retourne tous les clients connectés appartenant au même groupe
    synchronized List<TransportLocal> membres(String groupe) {
        List<TransportLocal> liste = new ArrayList<>();
        for (TransportLocal client : clients.values()) {
            if (client.getGroupe().equals(groupe)) {
                liste.add(client);
            }
        }
        return liste;
    }

    // Sélectionne et retire le prochain message à livrer
    private synchronized Envoi choisir() {
        if (enCours.isEmpty()) {
            return null;
        }
        Envoi choix = enCours.get(hasard.nextInt(enCours.size()));
        if (!melange) {
            // Mode FIFO par paire : garde l'ordre d'envoi entre "de" et "vers"
            for (Envoi e : enCours) {
                if (e.de().equals(choix.de()) && e.vers().equals(choix.vers())) {
                    choix = e;
                    break;
                }
            }
        }
        enCours.remove(choix);
        return choix;
    }

    // Livre un message en transit ; renvoie false si le réseau est vide
    public boolean livrerUn() {
        Envoi e = choisir();
        if (e == null) {
            return false;
        }
        TransportLocal client;
        synchronized (this) {
            client = clients.get(e.vers());
        }
        if (client != null) {
            client.recevoir(e.message());
        }
        return true;
    }

    // Livre tous les messages en attente jusqu'à épuisement
    public void livrerTout() {
        while (livrerUn()) {
            // Boucle jusqu'à ce qu'il n'y ait plus de message en transit
        }
    }

    // Efface tous les messages encore en cours de livraison
    public synchronized void vider() {
        enCours.clear();
    }
}