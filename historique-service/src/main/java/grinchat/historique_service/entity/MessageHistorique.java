package grinchat.historique_service.entity;

import grinchat.commun.TypeMessage;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@Entity
@Table(name = "messages_historique")
public class MessageHistorique {

    @Id
    private String id;

    @Column(nullable = false)
    private String groupe;

    @Column(nullable = false)
    private String emetteur;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TypeMessage type;

    @Column(columnDefinition = "TEXT")
    private String texte;

    private String reponseA;

    private long lamport;

    private long heureTelephone;

    @Column(nullable = false, updatable = false)
    private Instant dateEnregistrement;

    @ElementCollection
    @CollectionTable(
            name = "message_vecteurs",
            joinColumns = @JoinColumn(name = "message_id")
    )
    @MapKeyColumn(name = "noeud")
    @Column(name = "valeur")
    private Map<String, Integer> vecteur = new HashMap<>();

    @ElementCollection
    @CollectionTable(
            name = "message_donnees",
            joinColumns = @JoinColumn(name = "message_id")
    )
    @MapKeyColumn(name = "cle")
    @Column(name = "valeur")
    private Map<String, String> donnees = new HashMap<>();

    public MessageHistorique() {
    }

    @PrePersist
    public void definirDateEnregistrement() {
        if (dateEnregistrement == null) {
            dateEnregistrement = Instant.now();
        }
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getGroupe() {
        return groupe;
    }

    public void setGroupe(String groupe) {
        this.groupe = groupe;
    }

    public String getEmetteur() {
        return emetteur;
    }

    public void setEmetteur(String emetteur) {
        this.emetteur = emetteur;
    }

    public TypeMessage getType() {
        return type;
    }

    public void setType(TypeMessage type) {
        this.type = type;
    }

    public String getTexte() {
        return texte;
    }

    public void setTexte(String texte) {
        this.texte = texte;
    }

    public String getReponseA() {
        return reponseA;
    }

    public void setReponseA(String reponseA) {
        this.reponseA = reponseA;
    }

    public long getLamport() {
        return lamport;
    }

    public void setLamport(long lamport) {
        this.lamport = lamport;
    }

    public long getHeureTelephone() {
        return heureTelephone;
    }

    public void setHeureTelephone(long heureTelephone) {
        this.heureTelephone = heureTelephone;
    }

    public Instant getDateEnregistrement() {
        return dateEnregistrement;
    }

    public void setDateEnregistrement(Instant dateEnregistrement) {
        this.dateEnregistrement = dateEnregistrement;
    }

    public Map<String, Integer> getVecteur() {
        return vecteur;
    }

    public void setVecteur(Map<String, Integer> vecteur) {
        this.vecteur = vecteur;
    }

    public Map<String, String> getDonnees() {
        return donnees;
    }

    public void setDonnees(Map<String, String> donnees) {
        this.donnees = donnees;
    }
}
