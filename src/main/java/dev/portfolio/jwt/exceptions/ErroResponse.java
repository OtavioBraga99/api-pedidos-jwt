package dev.portfolio.jwt.exceptions;

public record ErroResponse(
        int status,
        String message
) {
}
