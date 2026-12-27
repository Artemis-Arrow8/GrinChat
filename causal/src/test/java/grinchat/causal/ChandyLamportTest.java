package grinchat.causal;

// Classes partagées du module commun
import grinchat.commun.ReseauLocal;
import grinchat.commun.TransportLocal;
// JUnit 5 : annotations et assertions de test
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

// Tests unitaires vérifiant la cohérence des clichés Chandy-Lamport et la restauration sans perte
public class ChandyLamportTest {

    private static final List<String> MEMBRES = List.of("awa", "bako", "cheick"); // Groupe de test

    // Instancie les participants du groupe "grin" reliés au même réseau FIFO simulé
    private List<Participant> creerGroupe(ReseauLocal reseau) {
        List<Participant> groupe = new ArrayList<>();
        for (String pseudo : MEMBRES) {
            groupe.add(new Participant(pseudo, "grin", MEMBRES, new TransportLocal(pseudo, "grin", reseau)));
        }
        return groupe;
    }

    // Rejoue 100 fois un trafic continu avec déclenchement de sauvegarde en plein vol
    @Test
    public void laSauvegardeEstCoherenteEtRienNEstPerdu() {
        for (int i = 0; i < 100; i++) {
            ReseauLocal reseau = new ReseauLocal(false, 0);
            List<Participant> groupe = creerGroupe(reseau);

            // Envois intercalés avant et pendant la sauvegarde (déclenchée à n == 2)
            for (int n = 0; n < 5; n++) {
                for (Participant p : groupe) {
                    p.envoyer("message " + n, null);
                    reseau.livrerUn();
                }
                if (n == 2) {
                    groupe.get(0).demarrerSauvegarde();
                }
            }
            reseau.livrerTout();

            // Vérifie que chaque membre a clôturé sa sauvegarde puis teste la coupure globale
            List<EtatLocal> etats = new ArrayList<>();
            for (Participant p : groupe) {
                assertTrue(p.getSauvegarde().estTerminee());
                etats.add(p.getSauvegarde().getEtat());
            }
            Coupure coupure = new Coupure(etats);
            assertTrue(coupure.estCoherente());

            // Après restauration (incluant les messages en transit), chacun retrouve l'historique complet
            int total = 0;
            for (int nombre : coupure.datation().values()) {
                total += nombre;
            }
            for (int k = 0; k < groupe.size(); k++) {
                groupe.get(k).restaurer(etats.get(k));
                assertEquals(total, groupe.get(k).getHistorique().size());
            }
        }
    }

    // Vérifie qu'une photo prise « à la même heure » sans protocole produit une coupure incohérente
    @Test
    public void laMemeHeurePhysiqueNeSuffitPas() {
        ReseauLocal reseau = new ReseauLocal(false, 0);
        List<Participant> groupe = creerGroupe(reseau);

        EtatLocal etatAwa = groupe.get(0).photo();
        groupe.get(0).envoyer("Rendez-vous à 18 h", null);
        reseau.livrerTout();
        EtatLocal etatBako = groupe.get(1).photo();

        assertFalse(new Coupure(List.of(etatAwa, etatBako)).estCoherente());
    }
}