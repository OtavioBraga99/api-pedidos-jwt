package dev.portfolio.jwt.dto.produtos;

import jakarta.persistence.Column;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record ProdutosRequestDTO(

        @NotBlank(message = "Nome do produto é obrigatorio")
        @Size(max = 150)
        String nome,

        @NotNull(message = "O valor não pode ser nulo")
        @Positive(message = "O valor deve ser maior que 0")
        @Column(nullable = false, precision = 10, scale = 2)
        BigDecimal preco,

        @NotNull(message = "Quantidade obrigatoria")
        @PositiveOrZero(message = "A quantidade não pode ser negativa")
        Integer quantidade,

        String imagemUrl
) {
}
