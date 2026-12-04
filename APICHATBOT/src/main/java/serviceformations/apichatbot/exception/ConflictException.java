package serviceformations.apichatbot.exception;

/** Opération refusée car elle entre en conflit avec l'état actuel des données : traduite en HTTP 409. */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
