package co.com.sti.usecase.exceptions;

public class ReportOperationException extends RuntimeException {
    public ReportOperationException(String message, Throwable cause) {
        super(message, cause);
    }
}
