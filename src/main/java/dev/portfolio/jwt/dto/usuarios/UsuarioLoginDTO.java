package dev.portfolio.jwt.dto.usuarios;

import jakarta.validation.constraints.NotBlank;

public record UsuarioLoginDTO(

        @NotBlank(message = "Login obrigatorio!")
        String login,

        @NotBlank(message = "Senha obrigatoria!")
        String senha
) {
}
