package dev.portfolio.jwt.dto.item_pedido;

import dev.portfolio.jwt.model.ItemPedido;

import java.math.BigDecimal;

public record ItemResponseDTO(
        Long produtoId,
        String nomeProduto,
        String imagemUrl,
        Integer quantidade,
        BigDecimal precoUnitario,
        BigDecimal subtotal
) {
    public static ItemResponseDTO from(ItemPedido item) {
        return new ItemResponseDTO(
                item.getProdutos().getId(),
                item.getProdutos().getNome(),
                item.getProdutos().getImagemUrl(),
                item.getQuantidade(),
                item.getPrecoUnitario(),
                item.getSubtotal()
        );
    }
}