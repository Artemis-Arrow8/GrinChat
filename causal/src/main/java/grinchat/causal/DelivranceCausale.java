package grinchat.causal;

// Classes partagées du module commun
import grinchat.commun.CoucheCausale;
import grinchat.commun.Message;
import grinchat.commun.TypeMessage;

import java.util.ArrayList;
// HashSet : ensemble sans doublons (utile pour les ids et les membres)
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
// Consumer : action à exécuter quand un message est délivré
import java.util.function.Consumer;

public class DelivranceCausale implements CoucheCausale {

    private String pseudo;                                        // Pseudo de l'utilisateur local
    private String groupe;                                        // Groupe actif
    private HorlogeLamport lamport = new HorlogeLamport();        // Horloge scalaire de Lamport
    private HorlogeVectorielle vecteur = new HorlogeVectorielle(); // Horloge vectorielle locale
    private List<Message> attente = new ArrayList<>();            // Tampon des messages arrivés trop tôt
    private Set<String> dejaVus = new HashSet<>();                // Ids déjà reçus (évite les doublons)
    private Set<String> partis = new HashSet<>();                 // Membres ayant quitté le groupe
    private Consumer<Message> traitant = m -> { };                // Callback de délivrance

    // Initialise la couche de livraison causale pour un membre et un groupe
    public DelivranceCausale(String pseudo, String groupe) {
        this.pseudo = pseudo;
        this.groupe = groupe;
    }

    // Crée un message CHAT, avance les horloges et copie le vecteur dans le message
    @Override
    public synchronized Message preparer(String texte, String reponseA) {
        vecteur.incrementer(pseudo);
        String id = pseudo + "-" + vecteur.get(pseudo);
        Message m = new Message(id, TypeMessage.CHAT, pseudo, groupe, texte);
        m.setReponseA(reponseA);
        m.setLamport(lamport.avancer());
        m.setVecteur(vecteur.copie());
        return m;
    }

    // Filtre, met en tampon puis tente de délivrer les messages reçus
    @Override
    public synchronized void recevoir(Message m) {
        // Ignore les messages de contrôle ou d'un autre groupe
        if (m.getType() != TypeMessage.CHAT || !groupe.equals(m.getGroupe())) {
            return;
        }
        // Ignore les doublons exacts
        if (!dejaVus.add(m.getId())) {
            return;
        }
        // Ignore les messages d'un membre parti ou déjà comptabilisés
        String emetteur = m.getEmetteur();
        if (partis.contains(emetteur) || m.getVecteur().get(emetteur) <= vecteur.get(emetteur)) {
            return;
        }
        lamport.recevoir(m.getLamport());
        attente.add(m);
        viderAttente();
    }

    // Enregistre la fonction appelée pour chaque message délivré dans l'ordre causal
    @Override
    public synchronized void surDelivrance(Consumer<Message> traitant) {
        this.traitant = traitant;
    }

    // Vérifie si les prérequis causaux de m sont satisfaits :
    // - c'est exactement le prochain message de l'émetteur (connu + 1)
    // - tous les autres messages connus de l'émetteur ont déjà été délivrés
    private boolean estDelivrable(Message m) {
        for (String membre : m.getVecteur().keySet()) {
            int recu = m.getVecteur().get(membre);
            int connu = vecteur.get(membre);
            if (membre.equals(m.getEmetteur())) {
                if (recu != connu + 1) {
                    return false;
                }
            } else if (recu > connu && !partis.contains(membre)) {
                return false;
            }
        }
        return true;
    }

    // Parcourt le tampon en boucle tant qu'au moins un message peut être délivré
    private void viderAttente() {
        boolean trouve = true;
        while (trouve) {
            trouve = false;
            for (Message m : new ArrayList<>(attente)) {
                if (estDelivrable(m)) {
                    attente.remove(m);
                    vecteur.incrementer(m.getEmetteur());
                    traitant.accept(m);
                    trouve = true;
                }
            }
        }
    }

    // --- Bonus : groupe de taille variable ---

    // Synchronise le vecteur local avec celui d'un membre déjà présent
    public synchronized void rejoindre(Map<String, Integer> vecteurDuGroupe) {
        vecteur.remplacer(vecteurDuGroupe);
    }

    // Retire un membre s'il n'a plus de message en attente, puis réévalue le tampon
    public synchronized boolean retirerMembre(String membre) {
        for (Message m : attente) {
            if (m.getEmetteur().equals(membre)) {
                return false;
            }
        }
        vecteur.retirer(membre);
        partis.add(membre);
        viderAttente();
        return true;
    }

    // --- Pour la sauvegarde ---

    // Retourne une copie du vecteur courant
    public synchronized Map<String, Integer> getVecteur() { return vecteur.copie(); }

    // Retourne la valeur courante de l'horloge de Lamport
    public synchronized long getLamport() { return lamport.getValeur(); }

    // Retourne une copie de la liste d'attente
    public synchronized List<Message> getAttente() { return new ArrayList<>(attente); }

    // Recharge l'état causal depuis un instantané (ex. reprise après sauvegarde)
    public synchronized void restaurer(EtatLocal etat) {
        vecteur.remplacer(etat.getVecteur());
        lamport.setValeur(etat.getLamport());
        attente = new ArrayList<>(etat.getAttente());
        dejaVus.clear();
        for (Message m : attente) {
            dejaVus.add(m.getId());
        }
    }
}