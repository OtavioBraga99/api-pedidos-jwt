package dev.portfolio.jwt.dto.status;

import dev.portfolio.jwt.enums.StatusPedido;
import jakarta.validation.constraints.NotNull;

public record StatusPedidoRequestDTO(

        @NotNull(message = "Status obrigatorio")
        StatusPedido status
) {
}
