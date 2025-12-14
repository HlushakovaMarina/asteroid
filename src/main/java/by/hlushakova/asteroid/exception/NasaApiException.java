package by.hlushakova.asteroid.exception;

public class NasaApiException extends RuntimeException {
    
    public NasaApiException(String message) {
        super(message);
    }
    
    public NasaApiException(String message, Throwable cause) {
        super(message, cause);
    }
}

