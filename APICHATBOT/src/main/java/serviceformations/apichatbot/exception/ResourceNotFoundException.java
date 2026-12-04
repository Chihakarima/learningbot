package serviceformations.apichatbot.exception;

/** Ressource introuvable : traduite en HTTP 404. */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String resource, Object id) {
        super(resource + " introuvable (id : " + id + ")");
    }

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
