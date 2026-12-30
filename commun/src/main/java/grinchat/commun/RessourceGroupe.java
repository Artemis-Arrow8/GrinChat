package grinchat.commun;

public interface RessourceGroupe {

    // Demande le jeton (attend si besoin), change le titre du groupe, puis libère le jeton
    void modifierTitre(String titre);

    // Demande le jeton (attend si besoin), épingle le message ciblé, puis libère le jeton
    void epingler(String idMessage);
}