package dev.gaurav.dark.exception;

public class EmailAlreadyExistsException extends RuntimeException {
    public EmailAlreadyExistsException() {
        super("An account with this email already exists. Try logging in instead.");
    }
    public EmailAlreadyExistsException(String errorMessage) {
        super(errorMessage);
    }
}
