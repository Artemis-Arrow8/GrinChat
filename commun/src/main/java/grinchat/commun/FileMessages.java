package grinchat.commun;

public interface FileMessages {

    // Ajoute un message dans la file (attend si la file est pleine)
    void deposer(Message m) throws InterruptedException;

    // Récupère et enlève le prochain message (attend si la file est vide)
    Message retirer() throws InterruptedException;
}