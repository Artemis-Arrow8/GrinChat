package grinchat.causal;

// Classe partagée du module commun
import grinchat.commun.Message;

import java.util.Map;
// TreeMap : garde les pseudos triés par ordre alphabétique
import java.util.TreeMap;

// Horloge vectorielle : compte, pour chaque membre, le dernier message connu de lui.
// Un membre absent vaut 0, donc la taille du vecteur peut évoluer.
public class HorlogeVectorielle {

    private Map<String, Integer> valeurs = new TreeMap<>(); // Compteurs par pseudo

    // Retourne le compteur d'un membre (0 s'il n'est pas encore connu)
    public int get(String pseudo) {
        return valeurs.getOrDefault(pseudo, 0);
    }

    // Fait avancer le compteur du membre local de 1
    public void incrementer(String pseudo) {
        valeurs.put(pseudo, get(pseudo) + 1);
    }

    // Supprime un membre de l'horloge (ex. après un départ)
    public void retirer(String pseudo) {
        valeurs.remove(pseudo);
    }

    // Renvoie une copie indépendante du vecteur courant
    public Map<String, Integer> copie() {
        return new TreeMap<>(valeurs);
    }

    // Remplace tout le vecteur par une nouvelle copie (ex. fusion après réception)
    public void remplacer(Map<String, Integer> nouvelles) {
        valeurs = new TreeMap<>(nouvelles);
    }

    // Teste si v1 <= v2 : chaque entrée de v1 ne dépasse pas celle de v2
    public static boolean inferieurOuEgal(Map<String, Integer> v1, Map<String, Integer> v2) {
        for (String pseudo : v1.keySet()) {
            if (v1.get(pseudo) > v2.getOrDefault(pseudo, 0)) {
                return false;
            }
        }
        return true;
    }

    // Indique si deux messages sont concurrents (aucun ne précède causalement l'autre)
    public static boolean concurrents(Message a, Message b) {
        return !inferieurOuEgal(a.getVecteur(), b.getVecteur())
                && !inferieurOuEgal(b.getVecteur(), a.getVecteur());
    }
}