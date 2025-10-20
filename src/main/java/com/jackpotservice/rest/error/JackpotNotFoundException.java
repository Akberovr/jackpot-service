package com.jackpotservice.rest.error;

public class JackpotNotFoundException extends RuntimeException {
    public JackpotNotFoundException(Long id) {
        super("No jackpot with id=" + id);
    }
}
