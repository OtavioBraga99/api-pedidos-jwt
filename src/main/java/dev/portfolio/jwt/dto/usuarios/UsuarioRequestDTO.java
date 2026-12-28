package dev.portfolio.jwt.dto.usuarios;

import dev.portfolio.jwt.enums.UsuarioRole;
import jakarta.validation.constraints.*;

public record UsuarioRequestDTO(

        @NotBlank(message = "O nome é obrigatorio!")
        @Size(min = 3, max = 150, message = "O nome deve ter entre 3 a 150 caracteres")
        String nome,

        @NotNull(message = "Idade obrigatoria!")
        @Positive(message = "A idade deve ser valida")
        Integer idade,

        @NotBlank
        String login,

        @NotBlank(message = "Senha obrigatoria!")
        @Size(min = 6, message = "Sua senha deve ter pelo menos 6 digitos")
        String senha
) {
}
