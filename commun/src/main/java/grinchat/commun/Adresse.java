package grinchat.commun;

import java.io.Serializable;

// Cette ligen sert a envoyer l'adresse sur le réseau (RMI)
public record Adresse(String ip, int port) implements Serializable {
}