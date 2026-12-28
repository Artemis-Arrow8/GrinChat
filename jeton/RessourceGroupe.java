public class RessourceGroupe {

    private String titre;
    private String messageEpingle;

    public RessourceGroupe(String titre) {
        this.titre = titre;
    }

    public void modifierTitre(String nouveauTitre) {
        titre = nouveauTitre;
        System.out.println("Nouveau titre : " + titre);
    }

    public void epingler(String idMessage) {
        messageEpingle = idMessage;
        System.out.println("Message épinglé : " + messageEpingle);
    }

    public String getTitre() {
        return titre;
    }

    public String getMessageEpingle() {
        return messageEpingle;
    }
}