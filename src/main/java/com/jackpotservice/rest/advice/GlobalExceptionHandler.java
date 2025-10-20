package com.jackpotservice.rest.advice;
import com.jackpotservice.rest.error.ApiError;
import com.jackpotservice.rest.error.JackpotNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(JackpotNotFoundException.class)
    public ResponseEntity<ApiError> handleJackpotNotFound(JackpotNotFoundException ex,
                                                          HttpServletRequest request) {
        var body = ApiError.of(
                HttpStatus.NOT_FOUND.value(),
                "Jackpot Not Found",
                ex.getMessage(),
                "Verify the jackpot id or create the jackpot before placing a bet.",
                request.getRequestURI()
        );
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleGeneric(Exception ex,
                                                  HttpServletRequest request) {
        var body = ApiError.of(
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                "Internal Server Error",
                ex.getMessage(),
                "Retry later or contact support if the issue persists.",
                request.getRequestURI()
        );
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);
    }
}
