package grinchat.causal;

// Classe partagée du module commun
import grinchat.commun.Message;

import java.util.List;
import java.util.Map;
// TreeMap : garde les pseudos triés par ordre alphabétique
import java.util.TreeMap;

// Coupure globale : ensemble des états locaux (photos) pris pour chaque membre
public class Coupure {

    private List<EtatLocal> etats;                  // Clichés locaux de tous les membres

    // Enregistre la liste des états locaux qui composent la coupure
    public Coupure(List<EtatLocal> etats) {
        this.etats = etats;
    }

    // Calcule V(C) : le maximum case par case des vecteurs (états + messages en attente)
    public Map<String, Integer> datation() {
        Map<String, Integer> resultat = new TreeMap<>();
        for (EtatLocal etat : etats) {
            garderMaximum(resultat, etat.getVecteur());
            for (Message m : etat.getAttente()) {
                garderMaximum(resultat, m.getVecteur());
            }
        }
        return resultat;
    }

    // Met à jour "resultat" avec le max de chaque entrée par rapport au vecteur "v"
    private void garderMaximum(Map<String, Integer> resultat, Map<String, Integer> v) {
        for (String pseudo : v.keySet()) {
            int max = Math.max(resultat.getOrDefault(pseudo, 0), v.get(pseudo));
            resultat.put(pseudo, max);
        }
    }

    // Vérifie la cohérence : aucun membre ne doit connaître plus de messages d'un émetteur
    // que ce que cet émetteur avait réellement envoyé dans sa propre photo
    public boolean estCoherente() {
        Map<String, Integer> vc = datation();
        for (EtatLocal etat : etats) {
            String pseudo = etat.getPseudo();
            int envoyes = etat.getVecteur().getOrDefault(pseudo, 0);
            if (vc.getOrDefault(pseudo, 0) > envoyes) {
                return false;
            }
        }
        return true;
    }

    // Affiche tous les états locaux, la datation V(C) et le résultat du test de cohérence
    public void afficher() {
        for (EtatLocal etat : etats) {
            etat.afficher();
        }
        System.out.println("  V(C) = " + datation());
        System.out.println("  Coupure cohérente ? " + (estCoherente() ? "OUI" : "NON"));
    }
}