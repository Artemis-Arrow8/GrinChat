package grinchat.causal;

// Classe partagée du module commun
import grinchat.commun.Message;

public class HorlogeLamport {

    private long valeur = 0;                        // Compteur courant de l'horloge

    // Événement local ou envoi : incrémente de 1 et renvoie la nouvelle valeur
    public long avancer() {
        valeur++;
        return valeur;
    }

    // Réception : garde max(locale, reçue) + 1 pour respecter la causalité
    public long recevoir(long valeurRecue) {
        valeur = Math.max(valeur, valeurRecue) + 1;
        return valeur;
    }

    // Lit la valeur actuelle de l'horloge
    public long getValeur() { return valeur; }

    // Force la valeur de l'horloge (utile pour les tests ou la reprise)
    public void setValeur(long valeur) { this.valeur = valeur; }

    // Compare deux messages selon l'ordre total (H, emetteur) pour départager les égalités
    public static int comparer(Message a, Message b) {
        if (a.getLamport() != b.getLamport()) {
            return Long.compare(a.getLamport(), b.getLamport());
        }
        return a.getEmetteur().compareTo(b.getEmetteur());
    }
}