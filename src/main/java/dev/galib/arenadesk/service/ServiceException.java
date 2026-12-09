package dev.galib.arenadesk.service;

/** A business rule was broken. The message is safe to show to the user. */
public class ServiceException extends RuntimeException {
    public ServiceException(String message) {
        super(message);
    }
}
