package dev.portfolio.jwt.dto.usuarios;

import jakarta.validation.constraints.*;

public record UsuarioUpdateDTO(

        @NotBlank(message = "O nome é obrigatorio!")
        @Size(min = 3, max = 150, message = "O nome deve ter entre 3 a 150 caracteres")
        String nome,

        @NotNull(message = "Idade obrigatoria")
        @Positive(message = "A idade deve ser valida")
        Integer idade
) {
}
