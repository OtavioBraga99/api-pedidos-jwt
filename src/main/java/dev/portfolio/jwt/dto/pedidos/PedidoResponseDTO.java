package dev.portfolio.jwt.dto.pedidos;

import dev.portfolio.jwt.dto.item_pedido.ItemResponseDTO;
import dev.portfolio.jwt.enums.StatusPedido;
import dev.portfolio.jwt.model.Pedido;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record PedidoResponseDTO(
        Long id,
        LocalDateTime dataPedido,
        StatusPedido status,
        List<ItemResponseDTO> itens,
        BigDecimal total
) {
    public static PedidoResponseDTO from (Pedido pedidos) {
        return new PedidoResponseDTO(
                pedidos.getId(),
                pedidos.getDataPedido(),
                pedidos.getStatus(),
                pedidos.getItens().stream().map(ItemResponseDTO::from).toList(),
                pedidos.getTotal()
        );
    }
}
