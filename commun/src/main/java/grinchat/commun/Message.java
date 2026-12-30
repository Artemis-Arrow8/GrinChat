package grinchat.commun;

import java.util.HashMap;
import java.util.Map;
// TreeMap : garde les clés triées 
import java.util.TreeMap;

public class Message {

    private String id;                              // Identifiant unique du message
    private TypeMessage type;                       // Type (CHAT, MARQUEUR, etc.)
    private String emetteur;                        // Qui envoie le message
    private String groupe;                          // Salon ou groupe cible
    private String reponseA;                        // Id du message auquel on répond
    private String texte;                           // Contenu du message
    private long lamport;                           // Horloge logique de Lamport
    private Map<String, Integer> vecteur = new TreeMap<>(); // Horloge vectorielle
    private long heureTelephone;                    // Heure locale d'envoi (ms)
    private Map<String, String> donnees = new HashMap<>(); // Infos en plus (clé/valeur)

    // Constructeur vide obligatoire pour la désérialisation JSON (Jackson)
    public Message() {
    }

    // Crée un message avec l'heure actuelle du téléphone
    public Message(String id, TypeMessage type, String emetteur, String groupe, String texte) {
        this.id = id;
        this.type = type;
        this.emetteur = emetteur;
        this.groupe = groupe;
        this.texte = texte;
        this.heureTelephone = System.currentTimeMillis();
    }

    // Duplique le message pour éviter de modifier l'original après envoi
    public Message copie() {
        Message m = new Message(id, type, emetteur, groupe, texte);
        m.reponseA = reponseA;
        m.lamport = lamport;
        m.vecteur = new TreeMap<>(vecteur);         // Copie séparée de la map triée
        m.heureTelephone = heureTelephone;
        m.donnees = new HashMap<>(donnees);         // Copie séparée des données annexes
        return m;
    }

    // Getters et setters pour lire/modifier chaque champ
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public TypeMessage getType() { return type; }
    public void setType(TypeMessage type) { this.type = type; }

    public String getEmetteur() { return emetteur; }
    public void setEmetteur(String emetteur) { this.emetteur = emetteur; }

    public String getGroupe() { return groupe; }
    public void setGroupe(String groupe) { this.groupe = groupe; }

    public String getReponseA() { return reponseA; }
    public void setReponseA(String reponseA) { this.reponseA = reponseA; }

    public String getTexte() { return texte; }
    public void setTexte(String texte) { this.texte = texte; }

    public long getLamport() { return lamport; }
    public void setLamport(long lamport) { this.lamport = lamport; }

    public Map<String, Integer> getVecteur() { return vecteur; }
    public void setVecteur(Map<String, Integer> vecteur) { this.vecteur = vecteur; }

    public long getHeureTelephone() { return heureTelephone; }
    public void setHeureTelephone(long heureTelephone) { this.heureTelephone = heureTelephone; }

    public Map<String, String> getDonnees() { return donnees; }
    public void setDonnees(Map<String, String> donnees) { this.donnees = donnees; }

    // Format lisible pour les logs et l'affichage console
    @Override
    public String toString() {
        return id + " " + emetteur + " : " + texte + " (H=" + lamport + ", V=" + vecteur + ")";
    }
}