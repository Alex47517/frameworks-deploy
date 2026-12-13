package sumdu.edu.ua.core.service;

public class CommentTooOldException extends RuntimeException {
    public CommentTooOldException(String message) {
        super(message);
    }
}
