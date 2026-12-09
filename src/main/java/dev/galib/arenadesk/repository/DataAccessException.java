package dev.galib.arenadesk.repository;

/** Unchecked wrapper for storage errors, so services do not depend on java.sql. */
public class DataAccessException extends RuntimeException {
    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
