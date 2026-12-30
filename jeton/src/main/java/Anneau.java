
import grinchat.commun.ReseauLocal;
import grinchat.commun.TransportLocal;

public class Anneau {

    private Noeud premier;

    public void ajouterNoeud(String nom, String groupe, ReseauLocal reseau) {

        TransportLocal transport = new TransportLocal(nom, groupe, reseau);
        Noeud nouveau = new Noeud(nom, transport);

        if (premier == null) {
            premier = nouveau;
            nouveau.setSuivant(nouveau);
        } else {
            Noeud dernier = premier;

            while (dernier.getSuivant() != premier) {
                dernier = dernier.getSuivant();
            }

            dernier.setSuivant(nouveau);
            nouveau.setSuivant(premier);
        }
    }

    public Noeud getPremier() {
        return premier;
    }
}
