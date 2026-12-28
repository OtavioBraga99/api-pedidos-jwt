package dev.portfolio.jwt.dto.item_pedido;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ItemRequestDTO(

        @NotNull(message = "Produto é obrigatorio")
        long produtoId,

        @NotNull(message = "Quantidade é obrigatória")
        @Positive(message = "A quantidade deve ser maior que zero")
        Integer quantidade
) {
}
