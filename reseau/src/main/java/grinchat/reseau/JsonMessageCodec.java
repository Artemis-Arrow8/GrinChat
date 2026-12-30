package grinchat.reseau;

import com.fasterxml.jackson.databind.ObjectMapper;
import grinchat.commun.Message;

/**
 * Cette classe permet de convertir les messages GrinChat
 * en format JSON et de reconstruire les objets Message
 * à partir des données JSON reçues.
 */
public class JsonMessageCodec {

    /**
     * ObjectMapper est fourni par la bibliothèque Jackson.
     * Il permet de faire la conversion entre les objets Java et JSON.
     *
     * L'objet est static pour être partagé par toutes les méthodes
     * de cette classe.
     */
    private static final ObjectMapper MAPPER = new ObjectMapper();

    /**
     * Constructeur privé pour empêcher la création d'objets
     * JsonMessageCodec.
     *
     * Cette classe contient uniquement des méthodes statiques.
     */
    private JsonMessageCodec() {
    }

    /**
     * Transforme un objet Message en texte JSON.
     *
     * @param message le message à convertir
     * @return une représentation JSON du message
     * @throws Exception si la conversion échoue
     */
    public static String encoder(Message message) throws Exception {

        return MAPPER.writeValueAsString(message);
    }

    /**
     * Transforme un texte JSON en objet Message.
     *
     * @param json les données JSON reçues
     * @return l'objet Message reconstruit
     * @throws Exception si le JSON est invalide ou si la conversion échoue
     */
    public static Message decoder(String json) throws Exception {

        return MAPPER.readValue(json, Message.class);
    }
}