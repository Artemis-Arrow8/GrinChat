
import grinchat.commun.TransportLocal;

public class Noeud {

    private String nom;
    private Noeud suivant;
    private TransportLocal transport;

    public Noeud(String nom, TransportLocal transport) {
        this.nom = nom;
        this.transport = transport;
    }

    public String getNom() {
        return nom;
    }

    public Noeud getSuivant() {
        return suivant;
    }

    public void setSuivant(Noeud suivant) {
        this.suivant = suivant;
    }

    public TransportLocal getTransport() {
        return transport;
    }
}
