public class Anneau {

    private Noeud premier;

    public void ajouterNoeud(String nom) {

        Noeud nouveau = new Noeud(nom);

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