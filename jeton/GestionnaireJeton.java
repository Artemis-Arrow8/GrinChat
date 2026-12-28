public class GestionnaireJeton {

    private Anneau anneau;
    private Noeud detenteur;
    private RessourceGroupe ressource;
    private Jeton jeton;

    public GestionnaireJeton() {

        anneau = new Anneau();

        anneau.ajouterNoeud("Membre 1");
        anneau.ajouterNoeud("Membre 2");
        anneau.ajouterNoeud("Membre 3");
        anneau.ajouterNoeud("Membre 4");

        detenteur = anneau.getPremier();

        jeton = new Jeton(1);

        ressource = new RessourceGroupe("Groupe GrinChat");
    }

    public void modifierTitre(String membre, String nouveauTitre) {

        if (membre.equals(detenteur.getNom())) {
            ressource.modifierTitre(nouveauTitre);
        } else {
            System.out.println(membre + " ne possède pas le jeton.");
        }
    }

    public void epingler(String membre, String idMessage) {

        if (membre.equals(detenteur.getNom())) {
            ressource.epingler(idMessage);
        } else {
            System.out.println(membre + " ne possède pas le jeton.");
        }
    }

    public void passerJeton() {

        detenteur = detenteur.getSuivant();

        System.out.println("Le jeton passe à : " + detenteur.getNom());
    }
}