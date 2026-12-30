package dev.portfolio.jwt.dto.pedidos;

import dev.portfolio.jwt.dto.item_pedido.ItemResponseDTO;
import dev.portfolio.jwt.enums.StatusPedido;
import dev.portfolio.jwt.model.Pedido;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record PedidoResponseDTO(
        Long id,
        String clienteNome,
        LocalDateTime dataPedido,
        StatusPedido status,
        List<ItemResponseDTO> itens,
        BigDecimal total
) {
    public static PedidoResponseDTO from (Pedido pedido) {
        return new PedidoResponseDTO(
                pedido.getId(),
                pedido.getUsuario().getNome(),
                pedido.getDataPedido(),
                pedido.getStatus(),
                pedido.getItens().stream().map(ItemResponseDTO::from).toList(),
                pedido.getTotal()
        );
    }
}
