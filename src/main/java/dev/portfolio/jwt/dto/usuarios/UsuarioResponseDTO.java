package dev.portfolio.jwt.dto.usuarios;

import dev.portfolio.jwt.enums.UsuarioRole;

public record UsuarioResponseDTO(
        Long id,
        String nome,
        Integer idade,
        UsuarioRole role
) {
}
