package grinchat.causal;

// Classe partagée du module commun
import grinchat.commun.Message;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

// Instantané (sauvegarde) de l'état d'un membre à un instant donné
public class EtatLocal {

    private String pseudo;                            // Membre concerné par la sauvegarde
    private List<Message> historique;                 // Messages déjà affichés/délivrés
    private List<Message> attente;                    // Messages encore bloqués en attente causale
    private Map<String, Integer> vecteur;             // Horloge vectorielle au moment du cliché
    private long lamport;                             // Horloge de Lamport au moment du cliché
    private List<Message> enTransit = new ArrayList<>(); // Messages encore sur le réseau vers ce membre

    // Construit un cliché en copiant les listes pour éviter les modifications externes
    public EtatLocal(String pseudo, List<Message> historique, List<Message> attente,
                     Map<String, Integer> vecteur, long lamport) {
        this.pseudo = pseudo;
        this.historique = new ArrayList<>(historique);
        this.attente = new ArrayList<>(attente);
        this.vecteur = vecteur;
        this.lamport = lamport;
    }

    // Accesseurs vers les différents éléments de la sauvegarde
    public String getPseudo() { return pseudo; }

    public List<Message> getHistorique() { return historique; }

    public List<Message> getAttente() { return attente; }

    public Map<String, Integer> getVecteur() { return vecteur; }

    public long getLamport() { return lamport; }

    public List<Message> getEnTransit() { return enTransit; }

    // Affiche un résumé lisible de l'état sauvegardé dans la console
    public void afficher() {
        System.out.println("  " + pseudo + " V=" + vecteur);
        for (Message m : historique) {
            System.out.println("     historique : " + m.getEmetteur() + " : " + m.getTexte());
        }
        for (Message m : enTransit) {
            System.out.println("     en transit : " + m.getEmetteur() + " : " + m.getTexte());
        }
    }
}