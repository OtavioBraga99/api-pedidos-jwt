package dev.portfolio.jwt.dto.pedidos;

import dev.portfolio.jwt.dto.item_pedido.ItemRequestDTO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record PedidoRequestDTO(

        @NotEmpty(message = "Pedido precisa de pelo menos um item")
        List<@Valid ItemRequestDTO> itens
) {
}
