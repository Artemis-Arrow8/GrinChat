package grinchat.commun;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

//Annuaire factice en mémoire (utile pour tester sans réseau RMI)
public class AnnuaireMemoire implements Annuaire {

    private Map<String, Adresse> adresses = new HashMap<>();              // Associe un pseudo à son adresse
    private Map<String, List<String>> groupes = new HashMap<>();          // Associe un groupe à la liste des pseudos

    @Override
    public synchronized void inscrire(String pseudo, String ip, int port, String groupe) {
        adresses.put(pseudo, new Adresse(ip, port));                      // Enregistre ou met à jour l'adresse
        if (!groupes.containsKey(groupe)) {                               // Crée le groupe s'il n'existe pas encore
            groupes.put(groupe, new ArrayList<>());
        }
        if (!groupes.get(groupe).contains(pseudo)) {                      // Évite les doublons dans le groupe
            groupes.get(groupe).add(pseudo);
        }
    }

    @Override
    public synchronized Adresse rechercher(String pseudo) {
        return adresses.get(pseudo);                                    // Renvoie l'adresse ou null si inconnu
    }

    @Override
    public synchronized List<String> membres(String groupe) {
        if (!groupes.containsKey(groupe)) {                               // Groupe vide si inexistant
            return new ArrayList<>();
        }
        return new ArrayList<>(groupes.get(groupe));                      // Copie pour protéger la liste interne
    }

    @Override
    public synchronized void quitter(String pseudo, String groupe) {
        if (groupes.containsKey(groupe)) {                               // Retire le membre s'il est dans le groupe
            groupes.get(groupe).remove(pseudo);
        }
    }
}